package me.oblivion.powers.task;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.data.PlayerDataManager;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;

import java.util.List;

public class TaskManager {

    private final OblivionPowers plugin;
    private final PlayerDataManager dataManager;

    public TaskManager(OblivionPowers plugin) {
        this.plugin = plugin;
        this.dataManager = plugin.getPlayerDataManager();
    }

    public boolean isTaskUnlocked(Player player, Task task) {
        PlayerData data = dataManager.getPlayerData(player);
        if (data.getOblivionType() != task.getOblivion()) return false;

        int ability = task.getAbilityNumber();

        if (ability == 1) return true;

        // Task 2 requires Task 1 completed
        if (ability == 2) {
            String prevId = TaskRegistry.getTaskId(task.getOblivion(), 1);
            return data.isTaskCompleted(prevId);
        }

        // Task 3 requires Task 2 completed
        if (ability == 3) {
            String prevId = TaskRegistry.getTaskId(task.getOblivion(), 2);
            return data.isTaskCompleted(prevId);
        }

        return false;
    }

    public boolean isTaskCompleted(Player player, Task task) {
        return dataManager.getPlayerData(player).isTaskCompleted(task.getId());
    }

    public int getProgress(Player player, Task task) {
        return dataManager.getPlayerData(player).getTaskProgress(task.getId());
    }

    public int getPercentage(Player player, Task task) {
        int progress = getProgress(player, task);
        int required = task.getRequiredAmount();
        if (required <= 0) return 0;
        return Math.min(100, (int) ((progress / (double) required) * 100));
    }

    public void addProgress(Player player, Task task, int amount) {
        if (!isTaskUnlocked(player, task)) return;
        if (isTaskCompleted(player, task)) return;

        PlayerData data = dataManager.getPlayerData(player);
        int current = data.getTaskProgress(task.getId());
        int newProgress = current + amount;
        data.setTaskProgress(task.getId(), newProgress);

        if (newProgress >= task.getRequiredAmount()) {
            completeTask(player, task);
        }
    }

    public void setProgress(Player player, Task task, int amount) {
        if (!isTaskUnlocked(player, task)) return;

        PlayerData data = dataManager.getPlayerData(player);
        data.setTaskProgress(task.getId(), amount);

        if (amount >= task.getRequiredAmount()) {
            completeTask(player, task);
        }
    }

    public void completeTask(Player player, Task task) {
        PlayerData data = dataManager.getPlayerData(player);
        if (data.isTaskCompleted(task.getId())) return;

        data.completeTask(task.getId());
        data.setTaskProgress(task.getId(), task.getRequiredAmount());

        // TODO: Later we will unlock the ability here + send message + play sound
        player.sendMessage("§d[Oblivion] §aTask completed: §f" + task.getDisplayName());
    }

    public List<Task> getPlayerTasks(Player player) {
        PlayerData data = dataManager.getPlayerData(player);
        if (data.getOblivionType() == null) return List.of();
        return TaskRegistry.getTasks(data.getOblivionType());
    }
}
