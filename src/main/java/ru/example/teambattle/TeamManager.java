package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamManager {

    private final TeamBattlePlugin plugin;
    private final Map<UUID, Team> teams = new HashMap<>();
    private final Map<UUID, int[]> stats = new HashMap<>(); // [0] убийства, [1] смерти

    public TeamManager(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    public Team getTeam(Player player) {
        return teams.get(player.getUniqueId());
    }

    public Team getTeamById(UUID id) {
        return teams.get(id);
    }

    public void setTeam(Player player, Team team) {
        teams.put(player.getUniqueId(), team);
        applyColor(player);
    }

    public void clearTeam(Player player) {
        teams.remove(player.getUniqueId());
        applyColor(player);
    }

    public void applyColor(Player player) {
        Team team = getTeam(player);
        NamedTextColor color = team != null ? team.color() : NamedTextColor.WHITE;
        Component name = Component.text(player.getName(), color);
        player.displayName(name);
        player.playerListName(name);
    }

    public void recordKill(Player killer) {
        stats.computeIfAbsent(killer.getUniqueId(), key -> new int[2])[0]++;
    }

    public void recordDeath(Player victim) {
        stats.computeIfAbsent(victim.getUniqueId(), key -> new int[2])[1]++;
    }

    public int getKills(UUID id) {
        int[] s = stats.get(id);
        return s == null ? 0 : s[0];
    }

    public int getDeaths(UUID id) {
        int[] s = stats.get(id);
        return s == null ? 0 : s[1];
    }

    public int teamKills(Team team) {
        int sum = 0;
        for (Map.Entry<UUID, Team> entry : teams.entrySet()) {
            if (entry.getValue() == team) sum += getKills(entry.getKey());
        }
        return sum;
    }

    public UUID topKiller() {
        UUID best = null;
        int bestKills = 0;
        for (Map.Entry<UUID, int[]> entry : stats.entrySet()) {
            if (entry.getValue()[0] > bestKills) {
                bestKills = entry.getValue()[0];
                best = entry.getKey();
            }
        }
        return best;
    }

    public void resetStats() {
        stats.clear();
    }

    public Location getSpawn(Team team) {
        return team == null ? null : plugin.getLocations().load("spawns." + team.name().toLowerCase());
    }

    public void teleportToSpawn(Player player) {
        Location spawn = getSpawn(getTeam(player));
        if (spawn != null) {
            player.teleport(spawn);
        } else {
            player.sendMessage(Component.text(
                    "Точка спавна команды ещё не установлена! Попросите админа выполнить /tb setspawn.",
                    NamedTextColor.RED));
        }
    }
}
