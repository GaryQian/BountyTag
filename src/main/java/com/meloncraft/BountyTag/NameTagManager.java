package com.meloncraft.BountyTag;

import java.text.DecimalFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public final class NameTagManager {

    private static final String TEAM_PREFIX = "bt_";

    private final BountyTag plugin;
    private final DecimalFormat format;

    public NameTagManager(BountyTag plugin) {
        this.plugin = plugin;
        this.format = new DecimalFormat(plugin.getConfig().getString("format", "#0"));
    }

    public void reload() {
        format.applyPattern(plugin.getConfig().getString("format", "#0"));
    }

    public void update(Player player, double value) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String teamName = teamName(player);
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
        }

        if (!team.hasEntry(player.getName())) {
            remove(player);
            team = scoreboard.getTeam(teamName);
            if (team == null) {
                team = scoreboard.registerNewTeam(teamName);
                team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
            }
            team.addEntry(player.getName());
        }

        team.prefix(formatPrefix(value));
    }

    public void remove(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team team : scoreboard.getTeams()) {
            if (!team.getName().startsWith(TEAM_PREFIX)) {
                continue;
            }
            if (team.hasEntry(player.getName())) {
                team.removeEntry(player.getName());
                if (team.getEntries().isEmpty()) {
                    team.unregister();
                }
                return;
            }
        }
    }

    private Component formatPrefix(double value) {
        String bountyLabel;
        if (value < 500) {
            bountyLabel = "0k ";
        } else {
            bountyLabel = format.format((value + 500) / 1000.0) + "k ";
        }
        return Component.text(bountyLabel, NamedTextColor.GOLD);
    }

    private String teamName(Player player) {
        String id = player.getUniqueId().toString().replace("-", "");
        return TEAM_PREFIX + id.substring(0, Math.min(12, id.length()));
    }
}
