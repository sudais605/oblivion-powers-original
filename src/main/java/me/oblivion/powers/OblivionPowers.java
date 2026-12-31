package me.oblivion.powers;

import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.aura.AuraManager;
import me.oblivion.powers.ceremony.CeremonyManager;
import me.oblivion.powers.command.AdminCommand;
import me.oblivion.powers.command.OblivionCommand;
import me.oblivion.powers.command.TaskCommand;
import me.oblivion.powers.command.TrustCommand;
import me.oblivion.powers.data.PlayerDataManager;
import me.oblivion.powers.listener.*;
import me.oblivion.powers.passive.PassiveManager;
import me.oblivion.powers.task.TaskManager;
import org.bukkit.plugin.java.JavaPlugin;

public class OblivionPowers extends JavaPlugin {

    private static OblivionPowers instance;

    private PlayerDataManager playerDataManager;
    private TaskManager taskManager;
    private AuraManager auraManager;
    private PassiveManager passiveManager;
    private CeremonyManager ceremonyManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Managers
        this.playerDataManager = new PlayerDataManager(this);
        this.taskManager = new TaskManager(this);
        this.auraManager = new AuraManager(this);
        this.passiveManager = new PassiveManager(this);
        this.ceremonyManager = new CeremonyManager(this);

        // Register abilities
        AbilityRegistry.registerAll(this);

        // Commands
        AdminCommand adminCommand = new AdminCommand(this);
        getCommand("oblivionadmin").setExecutor(adminCommand);
        getCommand("oblivionadmin").setTabCompleter(adminCommand);

        getCommand("oblivions").setExecutor(new OblivionCommand(this));
        getCommand("obliviontasks").setExecutor(new TaskCommand(this));
        getCommand("trust").setExecutor(new TrustCommand(this));

        // Listeners
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new SpecialItemListener(this), this);
        getServer().getPluginManager().registerEvents(new TaskListener(this), this);

        // Start systems
        auraManager.start();
        passiveManager.start();

        getLogger().info("OblivionPowers has been enabled!");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("OblivionPowers has been disabled!");
    }

    public static OblivionPowers getInstance() {
        return instance;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public TaskManager getTaskManager() {
        return taskManager;
    }

    public AuraManager getAuraManager() {
        return auraManager;
    }

    public PassiveManager getPassiveManager() {
        return passiveManager;
    }

    public CeremonyManager getCeremonyManager() {
        return ceremonyManager;
    }
}
