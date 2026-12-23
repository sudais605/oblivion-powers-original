package me.oblivion.powers.item;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.Ability;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.task.Task;
import me.oblivion.powers.task.TaskRegistry;
import me.oblivion.powers.util.PDCUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OblivionItem {

    public static ItemStack create(OblivionType type) {
        return create(type, 0, 0, 100, null);
    }

    public static ItemStack create(OblivionType type, int upgradeLevel, int deaths, int condition) {
        return create(type, upgradeLevel, deaths, condition, null);
    }

    public static ItemStack create(OblivionType type, int upgradeLevel, int deaths, int condition, Player player) {
        ItemStack item = new ItemStack(type.getDefaultMaterial());
        ItemMeta meta = item.getItemMeta();

        // Name
        meta.displayName(Component.text(type.getDisplayName() + " Oblivion")
                .color(NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        List<Component> lore = new ArrayList<>();

        lore.add(Component.empty());
        lore.add(Component.text("Type: ").color(NamedTextColor.GRAY)
                .append(Component.text(type.getDisplayName()).color(NamedTextColor.AQUA))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.text("Upgrade: ").color(NamedTextColor.GRAY)
                .append(Component.text(upgradeLevel == 0 ? "Default" : "Level " + upgradeLevel).color(NamedTextColor.GREEN))
                .decoration(TextDecoration.ITALIC, false));

        NamedTextColor condColor = condition <= 30 ? NamedTextColor.RED : (condition <= 60 ? NamedTextColor.YELLOW : NamedTextColor.GREEN);
        lore.add(Component.text("Condition: ").color(NamedTextColor.GRAY)
                .append(Component.text(condition + "%").color(condColor))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.text("Deaths: ").color(NamedTextColor.GRAY)
                .append(Component.text(deaths + "/10").color(NamedTextColor.RED))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.empty());
        lore.add(Component.text("Keybinds:").color(NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

        // Ability names with keybinds
        Ability a1 = AbilityRegistry.getAbility(type, 1);
        Ability a2 = AbilityRegistry.getAbility(type, 2);
        Ability a3 = AbilityRegistry.getAbility(type, 3);
        Ability a4 = AbilityRegistry.getAbility(type, 4);

        lore.add(Component.text("F » ").color(NamedTextColor.YELLOW)
                .append(Component.text(a1 != null ? a1.getName() : "Locked").color(NamedTextColor.WHITE))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.text("Shift+F » ").color(NamedTextColor.YELLOW)
                .append(Component.text(a2 != null ? a2.getName() : "Locked").color(NamedTextColor.WHITE))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.text("Shift+Left Click » ").color(NamedTextColor.YELLOW)
                .append(Component.text(a3 != null ? a3.getName() : "Locked").color(NamedTextColor.WHITE))
                .decoration(TextDecoration.ITALIC, false));

        lore.add(Component.text("Shift+Right Click » ").color(NamedTextColor.YELLOW)
                .append(Component.text(a4 != null ? a4.getName() : "Ultimate Locked").color(NamedTextColor.WHITE))
                .decoration(TextDecoration.ITALIC, false));

        // Tasks section
        if (player != null) {
            lore.add(Component.empty());
            lore.add(Component.text("Tasks:").color(NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true));

            PlayerData data = OblivionPowers.getInstance().getPlayerDataManager().getPlayerData(player);
            List<Task> tasks = TaskRegistry.getTasks(type);

            for (Task task : tasks) {
                boolean completed = data.isTaskCompleted(task.getId());
                int progress = data.getTaskProgress(task.getId());
                int required = task.getRequiredAmount();
                int percent = required > 0 ? Math.min(100, (int) ((progress / (double) required) * 100)) : 0;

                String status;
                NamedTextColor color;

                if (completed) {
                    status = "✔ Completed";
                    color = NamedTextColor.GREEN;
                } else if (!OblivionPowers.getInstance().getTaskManager().isTaskUnlocked(player, task)) {
                    status = "Locked";
                    color = NamedTextColor.DARK_GRAY;
                } else {
                    status = percent + "%";
                    color = NamedTextColor.YELLOW;
                }

                lore.add(Component.text(task.getDisplayName() + ": ").color(NamedTextColor.GRAY)
                        .append(Component.text(status).color(color))
                        .decoration(TextDecoration.ITALIC, false));
            }
        }

        lore.add(Component.empty());
        lore.add(Component.text("Cannot be dropped or stored").color(NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));

        meta.lore(lore);
        item.setItemMeta(meta);

        // PDC
        UUID uniqueId = UUID.randomUUID();
        PDCUtil.setOblivionType(item, type.name());
        PDCUtil.setUniqueId(item, uniqueId);
        PDCUtil.setUpgradeLevel(item, upgradeLevel);
        PDCUtil.setDeaths(item, deaths);
        PDCUtil.setCondition(item, condition);

        return item;
    }
}
