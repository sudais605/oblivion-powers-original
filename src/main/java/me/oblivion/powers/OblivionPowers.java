package me.oblivion.powers;

import me.oblivion.powers.config.ConfigManager;
import me.oblivion.powers.data.PlayerDataManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OblivionPowers extends JavaPlugin {

    private static OblivionPowers instance;
    private ConfigManager configManager;
    private PlayerDataManager playerDataManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.configManager.load();

        this.playerDataManager = new PlayerDataManager(this);
        this.playerDataManager.loadOnlinePlayers();

        getLogger().info("=================================");
        getLogger().info("  OblivionPowers Enabled");
        getLogger().info("  Version: " + getDescription().getVersion());
        getLogger().info("  Phase 3: Data System Ready");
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
}

private TaskManager taskManager;

// onEnable me:
this.taskManager = new TaskManager(this);

// Getter:
public TaskManager getTaskManager() {
    return taskManager;
}
