package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public class RoundManager {

    private final TeamBattlePlugin plugin;
    private int roundDuration;
    private int timeLeft;
    private BukkitTask task;

    public RoundManager(TeamBattlePlugin plugin) {
        this.plugin = plugin;
        roundDuration = plugin.getConfig().getInt("round-time-minutes", 15) * 60;
        timeLeft = roundDuration;
    }

    public void start() {
        stopTask();
        roundDuration = plugin.getConfig().getInt("round-time-minutes", 15) * 60;
        timeLeft = roundDuration;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public int getTimeLeft() { return timeLeft; }

    public String formatTime() {
        return String.format("%02d:%02d", timeLeft / 60, timeLeft % 60);
    }

    private void tick() {
        timeLeft--;
        if (timeLeft <= 0) {
            endRound();
            return;
        }
        if (timeLeft == 300) Bukkit.broadcast(Component.text("⏳ До конца раунда 5 минут!", NamedTextColor.YELLOW));
        if (timeLeft == 60) Bukkit.broadcast(Component.text("⏳ До конца раунда 1 минута!", NamedTextColor.YELLOW));
        if (timeLeft <= 10) Bukkit.broadcast(Component.text("Раунд закончится через " + timeLeft + " сек.", NamedTextColor.YELLOW));

        Component bar = Component.text("⏳ До конца раунда: " + formatTime(), NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(bar);
        }
    }

    public void endRound() {
        stopTask();

        Bukkit.broadcast(Component.text("════════ РАУНД ОКОНЧЕН ════════", NamedTextColor.GOLD));
        int red = plugin.getTeamManager().teamKills(Team.RED);
        int blue = plugin.getTeamManager().teamKills(Team.BLUE);
        Bukkit.broadcast(Component.text("Красные: " + red + " убийств  |  Синие: " + blue + " убийств", NamedTextColor.WHITE));

        NamedTextColor verdictColor = NamedTextColor.GRAY;
        String verdict = "Ничья!";
        if (red > blue) {
            verdict = "Победили Красные!";
            verdictColor = Team.RED.color();
        } else if (blue > red) {
            verdict = "Победили Синие!";
            verdictColor = Team.BLUE.color();
        }
        Bukkit.broadcast(Component.text(verdict, verdictColor));

        UUID top = plugin.getTeamManager().topKiller();
        if (top != null) {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(top);
            Team topTeam = plugin.getTeamManager().getTeamById(top);
            String name = offline.getName() != null ? offline.getName() : "???";
            Bukkit.broadcast(Component.text("Лучший убийца: ", NamedTextColor.GOLD)
                    .append(Component.text(name, topTeam != null ? topTeam.color() : NamedTextColor.WHITE))
                    .append(Component.text(" — " + plugin.getTeamManager().getKills(top) + " убийств", NamedTextColor.GOLD)));
        } else {
            Bukkit.broadcast(Component.text("Лучший убийца: убийств в раунде не было.", NamedTextColor.GRAY));
        }
        Bukkit.broadcast(Component.text("═══════════════════════════════", NamedTextColor.GOLD));

        // Телепорт всех в назначенную точку, сброс команд и статистики
        Location endPoint = plugin.getLocations().load("end-point");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (endPoint != null) player.teleport(endPoint);
            plugin.getTeamManager().clearTeam(player);
            plugin.giveSelector(player);
            plugin.openMenu(player);
        }
        plugin.getTeamManager().resetStats();

        long delay = plugin.getConfig().getLong("restart-delay-seconds", 10);
        Bukkit.getScheduler().runTaskLater(plugin, this::start, delay * 20L);
    }
}
