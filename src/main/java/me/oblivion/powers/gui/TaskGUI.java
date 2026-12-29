package me.oblivion.powers.gui;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.task.Task;
import me.oblivion.powers.task.TaskRegistry;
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

public class TaskGUI {

    public static void open(Player player) {
        PlayerData data = OblivionPowers.getInstance().getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();

        Inventory inv = Bukkit.createInventory(null, 27, Component.text("Oblivion Tasks").color(NamedTextColor.DARK_GREEN));

        if (type == null) {
            ItemStack none = new ItemStack(Material.BARRIER);
            ItemMeta meta = none.getItemMeta();
            meta.displayName(Component.text("No Oblivion").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
            none.setItemMeta(meta);
            inv.setItem(13, none);
            player.openInventory(inv);
            return;
        }

        List<Task> tasks = TaskRegistry.getTasks(type);
        int slot = 11;

        for (Task task : tasks) {
            boolean completed = data.isTaskCompleted(task.getId());
            int progress = data.getTaskProgress(task.getId());
            int required = task.getRequiredAmount();
            int percent = required > 0 ? Math.min(100, (int) ((progress / (double) required) * 100)) : 0;

            ItemStack item = new ItemStack(completed ? Material.LIME_DYE : Material.GRAY_DYE);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(task.getDisplayName()).color(completed ? NamedTextColor.GREEN : NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text(task.getDescription()).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            if (completed) {
                lore.add(Component.text("✔ Completed").color(NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
            } else {
                lore.add(Component.text("Progress: " + percent + "%").color(NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
                lore.add(Component.text(progress + " / " + required).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(lore);
            item.setItemMeta(meta);

            inv.setItem(slot++, item);
        }

        player.openInventory(inv);
    }
}
