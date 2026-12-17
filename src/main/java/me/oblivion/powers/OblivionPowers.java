package me.oblivion.powers;

import me.oblivion.powers.config.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OblivionPowers extends JavaPlugin {

    private static OblivionPowers instance;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize Config
        this.configManager = new ConfigManager(this);
        this.configManager.load();

        getLogger().info("OblivionPowers has been enabled successfully!");
        getLogger().info("Version: " + getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        getLogger().info("OblivionPowers has been disabled.");
    }

    public static OblivionPowers getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
