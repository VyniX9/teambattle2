package ru.example.teambattle;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class MenuListener implements Listener {

    private final TeamBattlePlugin plugin;

    public MenuListener(TeamBattlePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        ItemStack item = event.getItem();
        if (item == null || !plugin.isSelector(item)) return;
        event.setCancelled(true);
        plugin.openMenu(event.getPlayer());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null
                || !(event.getClickedInventory().getHolder() instanceof MenuHolder)) return;

        switch (event.getSlot()) {
            case 11 -> chooseTeam(player, Team.RED);
            case 15 -> chooseTeam(player, Team.BLUE);
        }
    }

    private void chooseTeam(Player player, Team team) {
        plugin.getTeamManager().setTeam(player, team);
        player.closeInventory();
        plugin.getTeamManager().teleportToSpawn(player);
        player.sendMessage(Component.text("Вы вступили в команду ", NamedTextColor.GRAY)
                .append(Component.text(team.displayName(), team.color())));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MenuHolder) event.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (plugin.isSelector(event.getItemDrop().getItemStack())) event.setCancelled(true);
    }
}
