package me.oblivion.powers.listener;

import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class ProtectionListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrop(PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        if (ItemManager.isOblivionItem(item) || PDCUtil.isSpecialItem(item)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot drop this item!");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        boolean isOblivion = ItemManager.isOblivionItem(current) || ItemManager.isOblivionItem(cursor)
                || PDCUtil.isSpecialItem(current) || PDCUtil.isSpecialItem(cursor);

        if (!isOblivion) return;

        InventoryType type = event.getInventory().getType();

        // Block putting into containers
        if (type == InventoryType.CHEST
                || type == InventoryType.ENDER_CHEST
                || type == InventoryType.BARREL
                || type == InventoryType.SHULKER_BOX
                || type == InventoryType.HOPPER
                || type == InventoryType.DROPPER
                || type == InventoryType.DISPENSER
                || type == InventoryType.FURNACE
                || type == InventoryType.BLAST_FURNACE
                || type == InventoryType.SMOKER
                || type == InventoryType.BREWING
                || type == InventoryType.ANVIL
                || type == InventoryType.SMITHING
                || type == InventoryType.GRINDSTONE
                || type == InventoryType.CARTOGRAPHY
                || type == InventoryType.LOOM
                || type == InventoryType.STONECUTTER
                || type == InventoryType.CRAFTING) {

            // Allow only moving inside player inventory
            if (event.getClickedInventory() != null && event.getClickedInventory().getType() != InventoryType.PLAYER) {
                event.setCancelled(true);
                event.getWhoClicked().sendMessage("§cYou cannot store Oblivion items here!");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        // Prevent Oblivion + special items from dropping
        event.getDrops().removeIf(item -> ItemManager.isOblivionItem(item) || PDCUtil.isSpecialItem(item));
    }
}
