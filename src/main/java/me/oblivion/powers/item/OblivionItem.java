package me.oblivion.powers.item;

import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.util.PDCUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OblivionItem {

    public static ItemStack create(OblivionType type) {
        return create(type, 0, 0, 100);
    }

    public static ItemStack create(OblivionType type, int upgradeLevel, int deaths, int condition) {
        ItemStack item = new ItemStack(type.getDefaultMaterial());
        ItemMeta meta = item.getItemMeta();

        // Display Name
        meta.displayName(Component.text(type.getDisplayName() + " Oblivion")
                .color(NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        // Basic Lore (later we will make dynamic)
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text(""));
        lore.add(Component.text("Type: ").color(NamedTextColor.GRAY)
                .append(Component.text(type.getDisplayName()).color(NamedTextColor.AQUA))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Upgrade Level: ").color(NamedTextColor.GRAY)
                .append(Component.text(upgradeLevel).color(NamedTextColor.GREEN))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Condition: ").color(NamedTextColor.GRAY)
                .append(Component.text(condition + "%").color(condition <= 30 ? NamedTextColor.RED : NamedTextColor.GREEN))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Deaths: ").color(NamedTextColor.GRAY)
                .append(Component.text(deaths + "/10").color(NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text(""));
        lore.add(Component.text("Right-click abilities coming soon...")
                .color(NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(lore);
        item.setItemMeta(meta);

        // Persistent Data
        UUID uniqueId = UUID.randomUUID();
        PDCUtil.setOblivionType(item, type.name());
        PDCUtil.setUniqueId(item, uniqueId);
        PDCUtil.setUpgradeLevel(item, upgradeLevel);
        PDCUtil.setDeaths(item, deaths);
        PDCUtil.setCondition(item, condition);

        return item;
    }
}
