package me.oblivion.powers.listener;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.task.Task;
import me.oblivion.powers.task.TaskManager;
import me.oblivion.powers.task.TaskRegistry;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;

public class TaskListener implements Listener {

    private final OblivionPowers plugin;

    public TaskListener(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    private void addProgress(Player player, String keyword, int amount) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null || data.isBroken()) return;

        for (Task task : TaskRegistry.getTasks(type)) {
            if (data.isTaskCompleted(task.getId())) continue;
            if (!plugin.getTaskManager().isTaskUnlocked(player, task)) continue;

            // Simple keyword matching for now
            if (task.getId().toLowerCase().contains(keyword) || 
                task.getDisplayName().toLowerCase().contains(keyword) ||
                task.getDescription().toLowerCase().contains(keyword)) {
                
                data.addTaskProgress(task.getId(), amount);
                int progress = data.getTaskProgress(task.getId());
                int required = task.getRequiredAmount();

                if (progress >= required) {
                    data.completeTask(task.getId());
                    player.sendMessage("§a§lTask Completed: §f" + task.getDisplayName());
                    player.playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
                } else {
                    int percent = (int) ((progress / (double) required) * 100);
                    if (progress % Math.max(1, required / 5) == 0) { // occasional update
                        player.sendActionBar(net.kyori.adventure.text.Component.text(
                                "§e" + task.getDisplayName() + ": §f" + percent + "%"));
                    }
                }
                plugin.getPlayerDataManager().savePlayerData(player);
            }
        }
    }

    // Kill tracking
    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;
        Player killer = event.getEntity().getKiller();
        addProgress(killer, "kill", 1);
        addProgress(killer, "slay", 1);
        addProgress(killer, "defeat", 1);
    }

    // Block break tracking
    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        addProgress(event.getPlayer(), "break", 1);
        addProgress(event.getPlayer(), "mine", 1);
        addProgress(event.getPlayer(), "harvest", 1);
    }

    // Movement / distance (simplified)
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
            event.getFrom().getBlockZ() == event.getTo().getBlockZ()) return;

        // Only count every few blocks to avoid spam
        if (Math.random() < 0.08) {
            addProgress(event.getPlayer(), "travel", 1);
            addProgress(event.getPlayer(), "run", 1);
            addProgress(event.getPlayer(), "move", 1);
        }
    }

    // XP gain
    @EventHandler
    public void onExp(PlayerExpChangeEvent event) {
        if (event.getAmount() > 0) {
            addProgress(event.getPlayer(), "xp", 1);
            addProgress(event.getPlayer(), "experience", 1);
        }
    }
}
