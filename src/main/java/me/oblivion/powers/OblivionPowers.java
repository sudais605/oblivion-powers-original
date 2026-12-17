package me.oblivion.powers;

import me.oblivion.powers.config.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OblivionPowers extends JavaPlugin {

    private static OblivionPowers instance;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.configManager.load();

        getLogger().info("=================================");
        getLogger().info("  OblivionPowers Enabled");
        getLogger().info("  Version: " + getDescription().getVersion());
        getLogger().info("  Phase 2: Items System Ready");
        getLogger().info("=================================");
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
