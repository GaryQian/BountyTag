package com.meloncraft.BountyTag;

import java.util.UUID;
import org.bukkit.entity.Player;

public final class PlayerValue {

    private final UUID playerId;
    private final Player player;
    private double value;

    public PlayerValue(Player player, double value) {
        this.player = player;
        this.playerId = player.getUniqueId();
        this.value = value;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Player getPlayer() {
        return player;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public boolean isPlayer(Player other) {
        return playerId.equals(other.getUniqueId());
    }
}
