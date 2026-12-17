package me.oblivion.powers.util;

import me.oblivion.powers.OblivionPowers;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public class PDCUtil {

    private static final OblivionPowers plugin = OblivionPowers.getInstance();

    public static final NamespacedKey KEY_OBLIVION_TYPE = new NamespacedKey(plugin, "oblivion_type");
    public static final NamespacedKey KEY_UNIQUE_ID = new NamespacedKey(plugin, "unique_id");
    public static final NamespacedKey KEY_UPGRADE_LEVEL = new NamespacedKey(plugin, "upgrade_level");
    public static final NamespacedKey KEY_DEATHS = new NamespacedKey(plugin, "deaths");
    public static final NamespacedKey KEY_CONDITION = new NamespacedKey(plugin, "condition");
    public static final NamespacedKey KEY_IS_OBLIVION = new NamespacedKey(plugin, "is_oblivion");

    public static final NamespacedKey KEY_SPECIAL_ITEM = new NamespacedKey(plugin, "special_item");

    public static void setOblivionType(ItemStack item, String type) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_OBLIVION_TYPE, PersistentDataType.STRING, type);
        meta.getPersistentDataContainer().set(KEY_IS_OBLIVION, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
    }

    public static String getOblivionType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(KEY_OBLIVION_TYPE, PersistentDataType.STRING);
    }

    public static void setUniqueId(ItemStack item, UUID uuid) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_UNIQUE_ID, PersistentDataType.STRING, uuid.toString());
        item.setItemMeta(meta);
    }

    public static UUID getUniqueId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(KEY_UNIQUE_ID, PersistentDataType.STRING);
        if (id == null) return null;
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static boolean isOblivionItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte value = item.getItemMeta().getPersistentDataContainer().get(KEY_IS_OBLIVION, PersistentDataType.BYTE);
        return value != null && value == 1;
    }

    public static void setUpgradeLevel(ItemStack item, int level) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_UPGRADE_LEVEL, PersistentDataType.INTEGER, level);
        item.setItemMeta(meta);
    }

    public static int getUpgradeLevel(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer level = item.getItemMeta().getPersistentDataContainer().get(KEY_UPGRADE_LEVEL, PersistentDataType.INTEGER);
        return level != null ? level : 0;
    }

    public static void setDeaths(ItemStack item, int deaths) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_DEATHS, PersistentDataType.INTEGER, deaths);
        item.setItemMeta(meta);
    }

    public static int getDeaths(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer deaths = item.getItemMeta().getPersistentDataContainer().get(KEY_DEATHS, PersistentDataType.INTEGER);
        return deaths != null ? deaths : 0;
    }

    public static void setCondition(ItemStack item, int condition) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_CONDITION, PersistentDataType.INTEGER, condition);
        item.setItemMeta(meta);
    }

    public static int getCondition(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 100;
        Integer condition = item.getItemMeta().getPersistentDataContainer().get(KEY_CONDITION, PersistentDataType.INTEGER);
        return condition != null ? condition : 100;
    }

    public static void setSpecialItem(ItemStack item, String type) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(KEY_SPECIAL_ITEM, PersistentDataType.STRING, type);
        item.setItemMeta(meta);
    }

    public static String getSpecialItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(KEY_SPECIAL_ITEM, PersistentDataType.STRING);
    }

    public static boolean isSpecialItem(ItemStack item) {
        return getSpecialItem(item) != null;
    }
}
