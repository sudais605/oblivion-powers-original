package me.oblivion.powers.listener;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.Ability;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class AbilityListener implements Listener {

    private final OblivionPowers plugin;

    public AbilityListener(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();

        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();

        if (!ItemManager.isOblivionItem(main) && !ItemManager.isOblivionItem(off)) {
            return;
        }

        event.setCancelled(true);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null) return;

        if (player.isSneaking()) {
            activateAbility(player, type, 2); // Shift + F
        } else {
            activateAbility(player, type, 1); // F
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!ItemManager.isOblivionItem(item)) {
            item = player.getInventory().getItemInOffHand();
            if (!ItemManager.isOblivionItem(item)) return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null) return;

        Action action = event.getAction();
        boolean sneaking = player.isSneaking();

        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (sneaking) {
                activateAbility(player, type, 3); // Shift + Left Click
            }
            return;
        }

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (sneaking) {
                activateAbility(player, type, 4); // Shift + Right Click (Ultimate)
            }
        }
    }

    private void activateAbility(Player player, OblivionType type, int number) {
        Ability ability = AbilityRegistry.getAbility(type, number);

        if (ability == null) {
            String possibleId = type.name().toLowerCase() + "_" + number;
            ability = AbilityRegistry.getById(possibleId);
        }

        if (ability == null) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cAbility not found (" + number + ")"));
            return;
        }

        ability.activate(player);
    }
}
