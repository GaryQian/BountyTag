package com.meloncraft.BountyTag;

import org.bukkit.scheduler.BukkitRunnable;

public final class RecalculateTask extends BukkitRunnable {

    private final BountyTag plugin;
    private final int half;

    public RecalculateTask(BountyTag plugin, int half) {
        this.plugin = plugin;
        this.half = half;
    }

    @Override
    public void run() {
        plugin.recalculate(half);
        plugin.check();
    }
}
