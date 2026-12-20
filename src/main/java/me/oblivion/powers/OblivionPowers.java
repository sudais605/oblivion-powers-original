package me.oblivion.powers;

import me.oblivion.powers.ability.AbilityListener;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.command.AdminCommand;
import me.oblivion.powers.config.ConfigManager;
import me.oblivion.powers.data.PlayerDataManager;
import me.oblivion.powers.task.TaskManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OblivionPowers extends JavaPlugin {

    private static OblivionPowers instance;

    private ConfigManager configManager;
    private PlayerDataManager playerDataManager;
    private TaskManager taskManager;

    @Override
    public void onEnable() {
        instance = this;

        // Config
        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.configManager.load();

        // Player Data
        this.playerDataManager = new PlayerDataManager(this);
        this.playerDataManager.loadOnlinePlayers();

        // Task System
        this.taskManager = new TaskManager(this);

        // Abilities
        AbilityRegistry.registerAll(this);
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);

        // Commands
        AdminCommand adminCommand = new AdminCommand(this);
        getCommand("oblivionadmin").setExecutor(adminCommand);
        getCommand("oblivionadmin").setTabCompleter(adminCommand);

        getLogger().info("=================================");
        getLogger().info("  OblivionPowers Enabled");
        getLogger().info("  Version: " + getDescription().getVersion());
        getLogger().info("  Admin Commands + Abilities Ready");
        getLogger().info("=================================");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("OblivionPowers has been disabled. All data saved.");
    }

    public static OblivionPowers getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public TaskManager getTaskManager() {
        return taskManager;
    }
}
