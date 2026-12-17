package me.oblivion.powers.item;

import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemManager {

    public static ItemStack createOblivion(OblivionType type) {
        return OblivionItem.create(type);
    }

    public static ItemStack createOblivion(OblivionType type, int upgradeLevel, int deaths, int condition) {
        return OblivionItem.create(type, upgradeLevel, deaths, condition);
    }

    public static boolean isOblivionItem(ItemStack item) {
        return PDCUtil.isOblivionItem(item);
    }

    public static OblivionType getOblivionType(ItemStack item) {
        String typeName = PDCUtil.getOblivionType(item);
        return OblivionType.fromString(typeName);
    }

    public static boolean hasOblivion(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isOblivionItem(item)) {
                return true;
            }
        }
        return false;
    }

    public static ItemStack getPlayerOblivion(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isOblivionItem(item)) {
                return item;
            }
        }
        return null;
    }

    public static void giveOblivion(Player player, OblivionType type) {
        // Remove any existing Oblivion first (critical rule)
        removeOblivion(player);

        ItemStack item = createOblivion(type);
        player.getInventory().addItem(item);
    }

    public static void removeOblivion(Player player) {
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (isOblivionItem(item)) {
                player.getInventory().setItem(i, null);
            }
        }
    }
}
