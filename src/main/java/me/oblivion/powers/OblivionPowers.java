package me.oblivion.powers;

import me.oblivion.powers.ability.AbilityListener;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.command.TrustCommand;
import me.oblivion.powers.command.AdminCommand;
import me.oblivion.powers.config.ConfigManager;
import me.oblivion.powers.data.PlayerDataManager;
import me.oblivion.powers.listener.DeathListener;
import me.oblivion.powers.listener.ProtectionListener;
import me.oblivion.powers.listener.SpecialItemListener;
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

    saveDefaultConfig();
    this.configManager = new ConfigManager(this);
    this.configManager.load();

    this.playerDataManager = new PlayerDataManager(this);
    this.playerDataManager.loadOnlinePlayers();

    this.taskManager = new TaskManager(this);

    new me.oblivion.powers.aura.AuraManager(this);

    new me.oblivion.powers.passive.PassiveManager(this);

    // Abilities
    AbilityRegistry.registerAll(this);
    getServer().getPluginManager().registerEvents(new AbilityListener(this), this);

    // Protection + Death + Special Items
    getServer().getPluginManager().registerEvents(new ProtectionListener(), this);
    getServer().getPluginManager().registerEvents(new DeathListener(this), this);
    getServer().getPluginManager().registerEvents(new SpecialItemListener(this), this);
    getServer().getPluginManager().registerEvents(new me.oblivion.powers.listener.TaskListener(this), this);

    // Commands
    AdminCommand adminCommand = new AdminCommand(this);
    getCommand("oblivionadmin").setExecutor(adminCommand);
    getCommand("oblivionadmin").setTabCompleter(adminCommand);

    TrustCommand trustCommand = new TrustCommand(this);
    getCommand("trust").setExecutor(trustCommand);
    getCommand("trust").setTabCompleter(trustCommand);
    getCommand("oblivions").setExecutor(new me.oblivion.powers.command.OblivionCommand());
    getCommand("obliviontasks").setExecutor(new me.oblivion.powers.command.TaskCommand());
    getCommand("oblivionadmin").setExecutor(new AdminCommand(this));
    getCommand("oblivionadmin").setTabCompleter(new AdminCommand(this));

    getLogger().info("=================================");
    getLogger().info("  OblivionPowers Enabled");
    getLogger().info("  Version: " + getDescription().getVersion());
    getLogger().info("=================================");
}

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("OblivionPowers disabled. Data saved.");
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
