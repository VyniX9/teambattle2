package ru.example.teambattle;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class TeamBattleExpansion extends PlaceholderExpansion {

    private final TeamBattlePlugin plugin;

    public TeamBattleExpansion(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override public @NotNull String getIdentifier() { return "tb"; }
    @Override public @NotNull String getAuthor() { return "you"; }
    @Override public @NotNull String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public @Nullable String onRequest(OfflinePlayer offline, @NotNull String params) {
        UUID id = offline == null ? null : offline.getUniqueId();
        return switch (params.toLowerCase()) {
            case "kills" -> id == null ? "0" : String.valueOf(plugin.getTeamManager().getKills(id));
            case "deaths" -> id == null ? "0" : String.valueOf(plugin.getTeamManager().getDeaths(id));
            case "team" -> {
                Team team = id == null ? null : plugin.getTeamManager().getTeamById(id);
                yield team == null ? "Без команды" : team.displayName();
            }
            case "time" -> plugin.getRoundManager().formatTime();
            default -> null;
        };
    }
}
