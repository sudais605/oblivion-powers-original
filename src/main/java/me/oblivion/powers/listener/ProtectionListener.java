package me.oblivion.powers.listener;

import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

public class ProtectionListener implements Listener {

    private boolean isProtected(ItemStack item) {
        return ItemManager.isOblivionItem(item) || PDCUtil.isSpecialItem(item);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrop(PlayerDropItemEvent event) {
        if (isProtected(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot drop this item!");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isProtected);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        boolean protectedItem = isProtected(current) || isProtected(cursor);
        if (!protectedItem) return;

        InventoryType topType = event.getView().getTopInventory().getType();

        // Block all containers
        if (topType != InventoryType.PLAYER && topType != InventoryType.CRAFTING) {
            event.setCancelled(true);
            player.sendMessage("§cYou cannot store Oblivion items here!");
        }
    }

    // Item Frame protection
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onItemFrame(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame frame)) return;

        ItemStack hand = event.getPlayer().getInventory().getItemInMainHand();
        if (isProtected(hand)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot put Oblivion items in item frames!");
        }
    }
}
