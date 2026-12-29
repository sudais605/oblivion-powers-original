package me.oblivion.powers.gui;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.Ability;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class OblivionGUI {

    public static void open(Player player) {
        PlayerData data = OblivionPowers.getInstance().getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();

        Inventory inv = Bukkit.createInventory(null, 27, Component.text("Your Oblivion").color(NamedTextColor.DARK_PURPLE));

        if (type == null) {
            ItemStack none = new ItemStack(Material.BARRIER);
            ItemMeta meta = none.getItemMeta();
            meta.displayName(Component.text("No Oblivion").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text("You don't have an Oblivion yet.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
            none.setItemMeta(meta);
            inv.setItem(13, none);
        } else {
            // Oblivion info
            ItemStack info = new ItemStack(type.getDefaultMaterial());
            ItemMeta meta = info.getItemMeta();
            meta.displayName(Component.text(type.getDisplayName() + " Oblivion").color(NamedTextColor.LIGHT_PURPLE).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.empty());
            lore.add(Component.text("Upgrade: ").color(NamedTextColor.GRAY).append(Component.text("Level " + data.getUpgradeLevel()).color(NamedTextColor.GREEN)).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Condition: ").color(NamedTextColor.GRAY).append(Component.text(data.getCondition() + "%").color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Deaths: ").color(NamedTextColor.GRAY).append(Component.text(data.getDeaths() + "/10").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            lore.add(Component.text("Keybinds:").color(NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("F » Ability 1").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Shift+F » Ability 2").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Shift+Left » Ability 3").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.text("Shift+Right » Ultimate").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
            info.setItemMeta(meta);
            inv.setItem(13, info);

            // Abilities preview
            for (int i = 1; i <= 4; i++) {
                Ability ability = AbilityRegistry.getAbility(type, i);
                ItemStack item = new ItemStack(i == 4 ? Material.NETHER_STAR : Material.PAPER);
                ItemMeta aMeta = item.getItemMeta();

                if (ability != null) {
                    boolean unlocked = (i == 4) ? data.getUpgradeLevel() >= 2 : data.isTaskCompleted(type.name() + "_" + i);
                    aMeta.displayName(Component.text(ability.getName()).color(unlocked ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
                    List<Component> aLore = new ArrayList<>();
                    aLore.add(Component.text(ability.getDescription()).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
                    aLore.add(Component.empty());
                    aLore.add(Component.text(unlocked ? "✔ Unlocked" : "✘ Locked").color(unlocked ? NamedTextColor.GREEN : NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
                    aMeta.lore(aLore);
                } else {
                    aMeta.displayName(Component.text("Unknown").color(NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
                }
                item.setItemMeta(aMeta);
                inv.setItem(10 + i, item);
            }
        }

        player.openInventory(inv);
    }
}
