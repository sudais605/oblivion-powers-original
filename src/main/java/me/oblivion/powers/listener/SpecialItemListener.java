package me.oblivion.powers.listener;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.item.SpecialItems;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.ThreadLocalRandom;

public class SpecialItemListener implements Listener {

    private final OblivionPowers plugin;

    public SpecialItemListener(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String type = PDCUtil.getSpecialItem(item);

        if (type == null) return;

        event.setCancelled(true);

        switch (type) {
            case "UPGRADER" -> useUpgrader(player, item);
            case "REPAIRER" -> useRepairer(player, item);
            case "REROLLER" -> useReroller(player, item);
        }
    }

    private void useUpgrader(Player player, ItemStack item) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.getOblivionType() == null) {
            player.sendMessage("§cYou don't have an Oblivion!");
            return;
        }

        int level = data.getUpgradeLevel();
        if (level >= 2) {
            player.sendMessage("§cYour Oblivion is already fully upgraded!");
            return;
        }

        data.setUpgradeLevel(level + 1);
        item.setAmount(item.getAmount() - 1);
        plugin.getPlayerDataManager().savePlayerData(player);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        player.sendMessage("§a§lOblivion upgraded to level " + data.getUpgradeLevel() + "!");
    }

    private void useRepairer(Player player, ItemStack item) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.getOblivionType() == null) {
            player.sendMessage("§cYou don't have an Oblivion!");
            return;
        }

        int deaths = data.getDeaths();
        if (deaths <= 0) {
            player.sendMessage("§aYour Oblivion is already at full condition!");
            return;
        }

        int newDeaths = Math.max(0, deaths - 2); // repairs 2 deaths
        data.setDeaths(newDeaths);
        data.setCondition(100 - (newDeaths * 10));

        if (newDeaths < 10) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }

        item.setAmount(item.getAmount() - 1);
        plugin.getPlayerDataManager().savePlayerData(player);

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.3f);
        player.sendMessage("§a§lOblivion repaired! Deaths: §e" + newDeaths + "/10");
    }

    private void useReroller(Player player, ItemStack item) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        OblivionType[] types = OblivionType.values();
        OblivionType newType = types[ThreadLocalRandom.current().nextInt(types.length)];

        // Prevent same Oblivion
        if (data.getOblivionType() != null) {
            while (newType == data.getOblivionType()) {
                newType = types[ThreadLocalRandom.current().nextInt(types.length)];
            }
        }

        ItemManager.giveOblivion(player, newType);
        data.setOblivionType(newType);
        data.setUpgradeLevel(0);
        data.setDeaths(0);
        data.setCondition(100);

        item.setAmount(item.getAmount() - 1);
        plugin.getPlayerDataManager().savePlayerData(player);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        player.sendMessage("§d§lYou rerolled into §f" + newType.getDisplayName() + "§d!");
    }
}
