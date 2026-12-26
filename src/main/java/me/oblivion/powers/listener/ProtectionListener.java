package me.oblivion.powers.listener;

import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

public class ProtectionListener implements Listener {

    private boolean isProtected(ItemStack item) {
        return item != null && (ItemManager.isOblivionItem(item) || PDCUtil.isSpecialItem(item));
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
        // Also keep it in inventory
        event.setKeepInventory(true); // temporary safety - better way below
    }

    // Better death handling
    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeathMonitor(PlayerDeathEvent event) {
        Player player = event.getEntity();
        // Force remove from drops again
        event.getDrops().removeIf(this::isProtected);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent event) {
        if (isProtected(event.getItemInHand())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot place Oblivion items!");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCraft(PrepareItemCraftEvent event) {
        for (ItemStack item : event.getInventory().getMatrix()) {
            if (isProtected(item)) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        if (!isProtected(current) && !isProtected(cursor)) return;

        InventoryType topType = event.getView().getTopInventory().getType();

        if (topType != InventoryType.PLAYER && topType != InventoryType.CRAFTING) {
            event.setCancelled(true);
            player.sendMessage("§cYou cannot store Oblivion items here!");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onItemFrame(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame)) return;

        ItemStack hand = event.getPlayer().getInventory().getItemInMainHand();
        if (isProtected(hand)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cYou cannot put Oblivion items in item frames!");
        }
    }
}
