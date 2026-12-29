package ru.example.teambattle;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class JoinListener implements Listener {

    private final TeamBattlePlugin plugin;

    public JoinListener(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getTeamManager().applyColor(player);
        Bukkit.getScheduler().runTask(plugin, () -> plugin.giveSelector(player));
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Location spawn = plugin.getTeamManager().getSpawn(plugin.getTeamManager().getTeam(player));
        if (spawn != null) event.setRespawnLocation(spawn);
        Bukkit.getScheduler().runTask(plugin, () -> plugin.giveSelector(player));
    }
}
