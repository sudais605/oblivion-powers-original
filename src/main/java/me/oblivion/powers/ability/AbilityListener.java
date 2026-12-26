package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.impl.DripstoneOrbit;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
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

    private boolean isHoldingOblivion(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();
        return ItemManager.isOblivionItem(main) || ItemManager.isOblivionItem(off);
    }

    // F = Ability 1
    // Shift + F = Ability 2
    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!isHoldingOblivion(player)) return;

        event.setCancelled(true);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null) return;

        if (data.isBroken()) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cYour Oblivion is broken!"));
            return;
        }

        int abilityNumber = player.isSneaking() ? 2 : 1;
        Ability ability = AbilityRegistry.getAbility(type, abilityNumber);

        if (ability != null && ability.canActivate(player)) {
            ability.activate(player);
        }
    }

    // Left Click = Dripstone shoot / Ability 3
    // Right Click = Ability 4 (Ultimate)
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        Action action = event.getAction();

        if (!isHoldingOblivion(player)) return;

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null) return;

        if (data.isBroken()) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cYour Oblivion is broken!"));
            return;
        }

        // ===== LEFT CLICK =====
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (!player.isSneaking()) {
                // Normal left click → Dripstone shoot
                DripstoneOrbit.tryShoot(player);
            } else {
                // Shift + Left Click → Ability 3
                Ability ability = AbilityRegistry.getAbility(type, 3);
                if (ability != null && ability.canActivate(player)) {
                    event.setCancelled(true);
                    ability.activate(player);
                }
            }
            return;
        }

        // ===== RIGHT CLICK =====
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Shift + Right Click → Ability 4 (Ultimate)
                Ability ability = AbilityRegistry.getAbility(type, 4);
                if (ability != null && ability.canActivate(player)) {
                    event.setCancelled(true);
                    ability.activate(player);
                }
            }
        }
    }
}
