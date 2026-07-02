package com.meloncraft.BountyTag;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class BountyTag extends JavaPlugin {

    private final Map<UUID, PlayerValue> players = new HashMap<>();
    private ItemValueService itemValueService;
    private NameTagManager nameTagManager;
    private DecimalFormat bountyFormat;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        itemValueService = new ItemValueService(this);
        nameTagManager = new NameTagManager(this);
        bountyFormat = new DecimalFormat(getConfig().getString("format", "#0"));

        new Listeners(this);

        for (Player player : getServer().getOnlinePlayers()) {
            trackPlayer(player);
        }

        int delay = getConfig().getInt("delay", 250);
        new RecalculateTask(this, 0).runTaskTimer(this, 60L, delay);
        new RecalculateTask(this, 1).runTaskTimer(this, 60L + (delay / 2), delay);
    }

    @Override
    public void onDisable() {
        for (PlayerValue playerValue : new ArrayList<>(players.values())) {
            nameTagManager.remove(playerValue.getPlayer());
        }
        players.clear();
    }

    public void trackPlayer(Player player) {
        double value = itemValueService.calculateInventory(player.getInventory());
        PlayerValue playerValue = new PlayerValue(player, value);
        players.put(player.getUniqueId(), playerValue);
        nameTagManager.update(player, value);
    }

    public void untrackPlayer(Player player) {
        players.remove(player.getUniqueId());
        nameTagManager.remove(player);
    }

    public PlayerValue getPlayerValue(Player player) {
        return players.get(player.getUniqueId());
    }

    public ItemValueService getItemValueService() {
        return itemValueService;
    }

    public NameTagManager getNameTagManager() {
        return nameTagManager;
    }

    public void recalculate(int half) {
        List<PlayerValue> playerValues = new ArrayList<>(players.values());
        int midpoint = playerValues.size() / 2;

        for (int index = 0; index < playerValues.size(); index++) {
            boolean firstHalf = index <= midpoint;
            if ((half == 0 && !firstHalf) || (half != 0 && firstHalf)) {
                continue;
            }

            PlayerValue playerValue = playerValues.get(index);
            Player player = playerValue.getPlayer();
            if (!player.isOnline()) {
                continue;
            }

            double value = itemValueService.calculateInventory(player.getInventory());
            playerValue.setValue(value);
            nameTagManager.update(player, value);
            maybeUnstuck(player);
        }
    }

    private void maybeUnstuck(Player player) {
        if (!getConfig().getBoolean("unstuck.enabled", false)) {
            return;
        }

        String worldName = getConfig().getString("unstuck.world", "world");
        World world = getServer().getWorld(worldName);
        if (world == null) {
            return;
        }

        Material blockType = world.getBlockAt(player.getLocation()).getType();
        List<String> blockNames = getConfig().getStringList("unstuck.blocks");
        if (!blockNames.contains(blockType.name())) {
            return;
        }

        Location destination = new Location(
                world,
                getConfig().getDouble("unstuck.x"),
                getConfig().getDouble("unstuck.y"),
                getConfig().getDouble("unstuck.z")
        );
        player.teleport(destination);
        getLogger().info("Teleported " + player.getName() + " to spawn (unstuck).");
    }

    public void check() {
        int onlineCount = getServer().getOnlinePlayers().size();
        if (players.size() != onlineCount) {
            getLogger().severe("Player list size mismatch: tracked " + players.size()
                    + ", online " + onlineCount + ". Resyncing.");
            resyncPlayers();
        }
    }

    private void resyncPlayers() {
        for (PlayerValue playerValue : new ArrayList<>(players.values())) {
            if (!playerValue.getPlayer().isOnline()) {
                nameTagManager.remove(playerValue.getPlayer());
            }
        }
        players.keySet().removeIf(uuid -> getServer().getPlayer(uuid) == null);

        for (Player player : getServer().getOnlinePlayers()) {
            if (!players.containsKey(player.getUniqueId())) {
                trackPlayer(player);
            }
        }
    }

    public void recalculateAll() {
        for (PlayerValue playerValue : players.values()) {
            Player player = playerValue.getPlayer();
            if (!player.isOnline()) {
                continue;
            }
            double value = itemValueService.calculateInventory(player.getInventory());
            playerValue.setValue(value);
            nameTagManager.update(player, value);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("retag")) {
            recalculateAll();
            sender.sendMessage(Component.text("Recalculated bounty values for all online players.", NamedTextColor.GREEN));
            return true;
        }

        if (command.getName().equalsIgnoreCase("bounty")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
                return true;
            }

            PlayerValue playerValue = getPlayerValue(player);
            if (playerValue == null) {
                sender.sendMessage(Component.text("Your bounty value is not available yet.", NamedTextColor.RED));
                return true;
            }

            player.sendMessage(Component.text("Your inventory value is ", NamedTextColor.DARK_RED)
                    .append(Component.text("$" + bountyFormat.format(playerValue.getValue()), NamedTextColor.GOLD)));
            return true;
        }

        return false;
    }
}
