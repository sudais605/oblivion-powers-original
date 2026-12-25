package me.oblivion.powers.data;

import me.oblivion.powers.oblivion.OblivionType;

import java.util.*;

public class PlayerData {

    private final UUID uuid;
    private OblivionType oblivionType;
    private UUID oblivionUniqueId;
    private int upgradeLevel;          // 0 = Default, 1 = Upgrade I, 2 = Upgrade II
    private int deaths;
    private int condition;             // 0-100

    // Task progress
    // Key = Task ID (example: "ASTRA_1", "STRENGTH_2")
    private final Map<String, Integer> taskProgress = new HashMap<>();
    private final Set<String> completedTasks = new HashSet<>();

    // Cooldowns (ability name → expire timestamp)
    private final Map<String, Long> cooldowns = new HashMap<>();

    // Trust system
    private final Set<UUID> trustedPlayers = new HashSet<>();

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.upgradeLevel = 0;
        this.deaths = 0;
        this.condition = 100;
    }

    // ========== Getters & Setters ==========

    public UUID getUuid() {
        return uuid;
    }

    public OblivionType getOblivionType() {
        return oblivionType;
    }

    public void setOblivionType(OblivionType oblivionType) {
        this.oblivionType = oblivionType;
    }

    public UUID getOblivionUniqueId() {
        return oblivionUniqueId;
    }

    public void setOblivionUniqueId(UUID oblivionUniqueId) {
        this.oblivionUniqueId = oblivionUniqueId;
    }

    public int getUpgradeLevel() {
        return upgradeLevel;
    }

    public void setUpgradeLevel(int upgradeLevel) {
        this.upgradeLevel = Math.max(0, Math.min(2, upgradeLevel));
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = Math.max(0, deaths);
    }

    public int getCondition() {
        return condition;
    }

    public void setCondition(int condition) {
        this.condition = Math.max(0, Math.min(100, condition));
    }

    public boolean isBroken() {
        return deaths >= 10 || condition <= 0;
    }

    // ===== Tasks =====

    public int getTaskProgress(String taskId) {
        return taskProgress.getOrDefault(taskId, 0);
    }

    public void setTaskProgress(String taskId, int progress) {
        taskProgress.put(taskId, Math.max(0, progress));
    }

    public void addTaskProgress(String taskId, int amount) {
        setTaskProgress(taskId, getTaskProgress(taskId) + amount);
    }

    public boolean isTaskCompleted(String taskId) {
        return completedTasks.contains(taskId);
    }

    public void completeTask(String taskId) {
        completedTasks.add(taskId);
    }

    public Set<String> getCompletedTasks() {
        return Collections.unmodifiableSet(completedTasks);
    }

    public Map<String, Integer> getTaskProgressMap() {
        return Collections.unmodifiableMap(taskProgress);
    }

    // ===== Cooldowns =====

    public boolean isOnCooldown(String ability) {
        Long expire = cooldowns.get(ability);
        return expire != null && System.currentTimeMillis() < expire;
    }

    public long getCooldownRemaining(String ability) {
        Long expire = cooldowns.get(ability);
        if (expire == null) return 0;
        return Math.max(0, expire - System.currentTimeMillis());
    }

    public void setCooldown(String ability, long durationMillis) {
        cooldowns.put(ability, System.currentTimeMillis() + durationMillis);
    }

    public void clearCooldown(String ability) {
        cooldowns.remove(ability);
    }

    public Map<String, Long> getCooldowns() {
        return Collections.unmodifiableMap(cooldowns);
    }

    // ===== Trust =====

    public void addTrusted(UUID target) {
        trustedPlayers.add(target);
    }

    public void removeTrusted(UUID target) {
        trustedPlayers.remove(target);
    }

    public boolean isTrusted(UUID target) {
        return trustedPlayers.contains(target);
    }

    public Set<UUID> getTrustedPlayers() {
        return Collections.unmodifiableSet(trustedPlayers);
    }

    public void clearTrusted() {

    private Set<UUID> trustedPlayers = new HashSet<>();

    public Set<UUID> getTrustedPlayers() {
    return trustedPlayers;
}

    public boolean isTrusted(UUID uuid) {
    return trustedPlayers.contains(uuid);
}

    public void addTrusted(UUID uuid) {
    trustedPlayers.add(uuid);
}

    public void removeTrusted(UUID uuid) {
    trustedPlayers.remove(uuid);
}
        trustedPlayers.clear();
    }
}
