package me.oblivion.powers.item;

import me.oblivion.powers.util.PDCUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SpecialItems {

    public static ItemStack createUpgrader() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Oblivion Upgrader").color(NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        meta.lore(List.of(
                Component.text("Right-click in air to upgrade").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("your Oblivion.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        PDCUtil.setSpecialItem(item, "UPGRADER");
        return item;
    }

    public static ItemStack createRepairer() {
        ItemStack item = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Oblivion Repairer").color(NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        meta.lore(List.of(
                Component.text("Right-click in air to repair").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("2 deaths (20% condition).").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        PDCUtil.setSpecialItem(item, "REPAIRER");
        return item;
    }

    public static ItemStack createReroller() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Oblivion Reroller").color(NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));
        meta.lore(List.of(
                Component.text("Right-click in air to reroll").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("your Oblivion randomly.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        PDCUtil.setSpecialItem(item, "REROLLER");
        return item;
    }
}
