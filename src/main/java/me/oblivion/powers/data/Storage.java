package me.oblivion.powers.data;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Storage {

    private final OblivionPowers plugin;
    private final File dataFolder;

    public Storage(OblivionPowers plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public PlayerData loadPlayerData(UUID uuid) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        PlayerData data = new PlayerData(uuid);

        if (!file.exists()) {
            return data;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        // Basic info
        String typeName = config.getString("oblivion-type");
        if (typeName != null) {
            data.setOblivionType(OblivionType.fromString(typeName));
        }

        String uniqueId = config.getString("oblivion-unique-id");
        if (uniqueId != null) {
            try {
                data.setOblivionUniqueId(UUID.fromString(uniqueId));
            } catch (IllegalArgumentException ignored) {}
        }

        data.setUpgradeLevel(config.getInt("upgrade-level", 0));
        data.setDeaths(config.getInt("deaths", 0));
        data.setCondition(config.getInt("condition", 100));

        // Tasks
        ConfigurationSection taskSection = config.getConfigurationSection("tasks.progress");
        if (taskSection != null) {
            for (String key : taskSection.getKeys(false)) {
                data.setTaskProgress(key, taskSection.getInt(key));
            }
        }

        List<String> completed = config.getStringList("tasks.completed");
        for (String task : completed) {
            data.completeTask(task);
        }

        // Cooldowns
        ConfigurationSection cooldownSection = config.getConfigurationSection("cooldowns");
        if (cooldownSection != null) {
            for (String key : cooldownSection.getKeys(false)) {
                long expire = cooldownSection.getLong(key);
                if (expire > System.currentTimeMillis()) {
                    data.setCooldown(key, expire - System.currentTimeMillis());
                }
            }
        }

        // Trust
        List<String> trusted = config.getStringList("trusted");
        for (String id : trusted) {
            try {
                data.addTrusted(UUID.fromString(id));
            } catch (IllegalArgumentException ignored) {}
        }

        return data;
    }

    public void savePlayerData(PlayerData data) {
        File file = new File(dataFolder, data.getUuid().toString() + ".yml");
        YamlConfiguration config = new YamlConfiguration();

        if (data.getOblivionType() != null) {
            config.set("oblivion-type", data.getOblivionType().name());
        }
        if (data.getOblivionUniqueId() != null) {
            config.set("oblivion-unique-id", data.getOblivionUniqueId().toString());
        }

        config.set("upgrade-level", data.getUpgradeLevel());
        config.set("deaths", data.getDeaths());
        config.set("condition", data.getCondition());

        // Tasks
        for (Map.Entry<String, Integer> entry : data.getTaskProgressMap().entrySet()) {
            config.set("tasks.progress." + entry.getKey(), entry.getValue());
        }
        config.set("tasks.completed", new ArrayList<>(data.getCompletedTasks()));

        // Cooldowns
        for (Map.Entry<String, Long> entry : data.getCooldowns().entrySet()) {
            if (entry.getValue() > System.currentTimeMillis()) {
                config.set("cooldowns." + entry.getKey(), entry.getValue());
            }
        }

        // Trust
        List<String> trustedList = new ArrayList<>();
        for (UUID id : data.getTrustedPlayers()) {
            trustedList.add(id.toString());
        }
        config.set("trusted", trustedList);

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data for " + data.getUuid());
            e.printStackTrace();
        }
    }

    public void deletePlayerData(UUID uuid) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        if (file.exists()) {
            file.delete();
        }
    }
}
