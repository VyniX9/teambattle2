package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.util.List;

public final class TeamBattlePlugin extends JavaPlugin {

    private TeamManager teamManager;
    private RoundManager roundManager;
    private LocationStore locations;
    private NamespacedKey selectorKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        selectorKey = new NamespacedKey(this, "team_selector");

        locations = new LocationStore(this);
        teamManager = new TeamManager(this);
        roundManager = new RoundManager(this);

        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        registerCommands(new TeamBattleCommand(this));

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new TeamBattleExpansion(this).register();
            getLogger().info("PlaceholderAPI найдена — плейсхолдеры %tb_kills%, %tb_deaths%, %tb_team%, %tb_time% активны.");
        } else {
            getLogger().info("PlaceholderAPI не найдена — плейсхолдеры работать не будут.");
        }

        roundManager.start();
        getLogger().info("TeamBattle запущен. Задайте точки: /tb setspawn red|blue, /tb setend, затем /tb start.");
    }

    @Override
    public void onDisable() {
        roundManager.stopTask();
    }

    private void registerCommands(TeamBattleCommand executor) {
        PluginCommand cmd = getCommand("teambattle");
        if (cmd != null) {
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
            return;
        }
        // Страховка: если plugin.yml в jar не содержал секции команд,
        // регистрируем команду напрямую в карту команд сервера.
        try {
            Field field = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            field.setAccessible(true);
            CommandMap map = (CommandMap) field.get(Bukkit.getServer());
            PluginCommand fallback = PluginCommand.class
                    .getDeclaredConstructor(String.class, org.bukkit.plugin.Plugin.class)
                    .newInstance("teambattle", this);
            fallback.setExecutor(executor);
            fallback.setTabCompleter(executor);
            fallback.setAliases(List.of("tb", "teams"));
            map.register("teambattle", fallback);
            getLogger().info("Команды зарегистрированы напрямую (без plugin.yml).");
        } catch (Exception ex) {
            getLogger().severe("Не удалось зарегистрировать команду /tb: " + ex.getMessage());
        }
    }

    public TeamManager getTeamManager() { return teamManager; }
    public RoundManager getRoundManager() { return roundManager; }
    public LocationStore getLocations() { return locations; }

    public boolean isSelector(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(selectorKey, PersistentDataType.BYTE);
    }

    public ItemStack createSelector() {
        Material material = Material.matchMaterial(getConfig().getString("selector-material", "NETHER_STAR"));
        if (material == null) material = Material.NETHER_STAR;
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Выбор команды", NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Возьмите в руку и нажмите ПКМ,", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("чтобы открыть меню выбора команды.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(selectorKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    public void giveSelector(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isSelector(item)) return;
        }
        player.getInventory().addItem(createSelector());
    }

    public void openMenu(Player player) {
        MenuHolder holder = new MenuHolder();
        Inventory menu = Bukkit.createInventory(holder, 27,
                Component.text("Выбор команды", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        holder.setInventory(menu);

        ItemStack red = new ItemStack(Material.RED_BANNER);
        ItemMeta redMeta = red.getItemMeta();
        redMeta.displayName(Component.text("Красные", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        redMeta.lore(List.of(Component.text("Нажмите, чтобы вступить в команду Красных", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        red.setItemMeta(redMeta);

        ItemStack blue = new ItemStack(Material.BLUE_BANNER);
        ItemMeta blueMeta = blue.getItemMeta();
        blueMeta.displayName(Component.text("Синие", NamedTextColor.BLUE).decoration(TextDecoration.ITALIC, false));
        blueMeta.lore(List.of(Component.text("Нажмите, чтобы вступить в команду Синих", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
        blue.setItemMeta(blueMeta);

        menu.setItem(11, red);
        menu.setItem(15, blue);
        player.openInventory(menu);
    }
}
