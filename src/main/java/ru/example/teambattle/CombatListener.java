package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class CombatListener implements Listener {

    private final TeamBattlePlugin plugin;

    public CombatListener(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFriendlyFire(EntityDamageByEntityEvent event) {
        Player damager = resolvePlayer(event.getDamager());
        if (damager == null || !(event.getEntity() instanceof Player victim)) return;

        Team attackerTeam = plugin.getTeamManager().getTeam(damager);
        Team victimTeam = plugin.getTeamManager().getTeam(victim);
        if (attackerTeam != null && attackerTeam == victimTeam) {
            event.setCancelled(true);
            damager.sendActionBar(Component.text("Нельзя бить игроков своей команды!", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        plugin.getTeamManager().recordDeath(victim);
        if (killer == null || killer == victim) return;

        plugin.getTeamManager().recordKill(killer);

        Team killerTeam = plugin.getTeamManager().getTeam(killer);
        Team victimTeam = plugin.getTeamManager().getTeam(victim);

        Component message = Component.empty()
                .append(Component.text(killer.getName(),
                        killerTeam != null ? killerTeam.color() : NamedTextColor.WHITE))
                .append(Component.text(" убил ", NamedTextColor.GRAY))
                .append(Component.text(victim.getName(),
                        victimTeam != null ? victimTeam.color() : NamedTextColor.WHITE));
        event.deathMessage(message);
    }

    private Player resolvePlayer(Entity entity) {
        if (entity instanceof Player player) return player;
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) return shooter;
        return null;
    }
}
