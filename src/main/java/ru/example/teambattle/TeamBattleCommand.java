package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TeamBattleCommand implements CommandExecutor, TabCompleter {

    private final TeamBattlePlugin plugin;

    public TeamBattleCommand(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, String[] args) {
        if (!sender.hasPermission("teambattle.admin")) {
            sender.sendMessage(Component.text("Недостаточно прав.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "setspawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("Эта команда работает только из игры.", NamedTextColor.RED));
                    return true;
                }
                if (args.length < 2 || (!args[1].equalsIgnoreCase("red") && !args[1].equalsIgnoreCase("blue"))) {
                    sender.sendMessage(Component.text("Использование: /tb setspawn <red|blue>", NamedTextColor.YELLOW));
                    return true;
                }
                plugin.getLocations().save("spawns." + args[1].toLowerCase(), player.getLocation());
                sender.sendMessage(Component.text("Точка спавна команды " + args[1].toLowerCase() + " установлена на вашей позиции.", NamedTextColor.GREEN));
            }
            case "setend" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("Эта команда работает только из игры.", NamedTextColor.RED));
                    return true;
                }
                plugin.getLocations().save("end-point", player.getLocation());
                sender.sendMessage(Component.text("Точка телепортации после конца раунда установлена.", NamedTextColor.GREEN));
            }
            case "start" -> {
                plugin.getRoundManager().start();
                int minutes = plugin.getConfig().getInt("round-time-minutes", 15);
                plugin.getServer().broadcast(Component.text(
                        "⚔ Раунд начался! Длительность: " + minutes + " мин. Возьмите предмет выбора команды и нажмите ПКМ.",
                        NamedTextColor.GOLD));
            }
            case "stop" -> {
                plugin.getRoundManager().stopTask();
                plugin.getServer().broadcast(Component.text("Таймер раунда остановлен.", NamedTextColor.YELLOW));
            }
            case "reload" -> {
                plugin.reloadConfig();
                sender.sendMessage(Component.text("Конфиг перезагружен.", NamedTextColor.GREEN));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("TeamBattle:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/tb setspawn <red|blue> — точка спавна команды", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/tb setend — точка, куда телепортируют после раунда", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/tb start — запустить раунд заново", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/tb stop — остановить таймер", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/tb reload — перезагрузить конфиг", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String label, String[] args) {
        if (args.length == 1) return List.of("setspawn", "setend", "start", "stop", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("setspawn")) return List.of("red", "blue");
        return List.of();
    }
}
