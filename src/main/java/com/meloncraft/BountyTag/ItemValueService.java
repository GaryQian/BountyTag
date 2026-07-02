package com.meloncraft.BountyTag;

import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class ItemValueService {

    private final BountyTag plugin;
    private final Map<Material, Double> values = new EnumMap<>(Material.class);

    public ItemValueService(BountyTag plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        values.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("values");
        if (section == null) {
            plugin.getLogger().warning("No 'values' section found in config.yml");
            return;
        }

        for (String key : section.getKeys(false)) {
            Material material = Material.matchMaterial(key);
            if (material == null) {
                plugin.getLogger().log(Level.WARNING, "Unknown material in config: {0}", key);
                continue;
            }
            values.put(material, section.getDouble(key));
        }
    }

    public double getValue(Material material) {
        return values.getOrDefault(material, 0.0);
    }

    public double calculateInventory(PlayerInventory inventory) {
        double total = 0.0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            total += stack.getAmount() * getValue(stack.getType());
        }
        return total;
    }

    public double calculateItemStack(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return 0.0;
        }
        return stack.getAmount() * getValue(stack.getType());
    }
}
