package com.meloncraft.BountyTag;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class Listeners implements Listener {

    private final BountyTag plugin;

    public Listeners(BountyTag plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.trackPlayer(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.untrackPlayer(event.getPlayer());
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PlayerValue playerValue = plugin.getPlayerValue(player);
        if (playerValue == null) {
            return;
        }

        double delta = plugin.getItemValueService().calculateItemStack(event.getItem().getItemStack());
        playerValue.setValue(playerValue.getValue() + delta);
        plugin.getNameTagManager().update(player, playerValue.getValue());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        PlayerValue playerValue = plugin.getPlayerValue(event.getPlayer());
        if (playerValue == null) {
            return;
        }

        double delta = plugin.getItemValueService().calculateItemStack(event.getItemDrop().getItemStack());
        playerValue.setValue(playerValue.getValue() - delta);
        plugin.getNameTagManager().update(event.getPlayer(), playerValue.getValue());
    }
}
