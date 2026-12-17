package me.oblivion.powers.config;

import me.oblivion.powers.OblivionPowers;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final OblivionPowers plugin;
    private FileConfiguration config;

    private final Map<String, Material> oblivionMaterials = new HashMap<>();
    private Material upgraderMaterial;
    private Material repairerMaterial;
    private Material rerollerMaterial;

    public ConfigManager(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        // Load Oblivion base materials
        oblivionMaterials.clear();
        String[] types = {"astra", "strength", "time", "lightning", "speed",
                "void", "frost", "nature", "blood", "universe"};

        for (String type : types) {
            String matName = config.getString("oblivion-items." + type, "STONE");
            Material mat = Material.matchMaterial(matName);
            if (mat == null) {
                plugin.getLogger().warning("Invalid material for " + type + ": " + matName + " → using STONE");
                mat = Material.STONE;
            }
            oblivionMaterials.put(type.toUpperCase(), mat);
        }

        upgraderMaterial = Material.matchMaterial(config.getString("special-items.upgrader", "NETHER_STAR"));
        repairerMaterial = Material.matchMaterial(config.getString("special-items.repairer", "AMETHYST_SHARD"));
        rerollerMaterial = Material.matchMaterial(config.getString("special-items.reroller", "NETHER_STAR"));

        if (upgraderMaterial == null) upgraderMaterial = Material.NETHER_STAR;
        if (repairerMaterial == null) repairerMaterial = Material.AMETHYST_SHARD;
        if (rerollerMaterial == null) rerollerMaterial = Material.NETHER_STAR;
    }

    public Material getOblivionMaterial(String type) {
        return oblivionMaterials.getOrDefault(type.toUpperCase(), Material.STONE);
    }

    public Material getUpgraderMaterial() {
        return upgraderMaterial;
    }

    public Material getRepairerMaterial() {
        return repairerMaterial;
    }

    public Material getRerollerMaterial() {
        return rerollerMaterial;
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public boolean isCeremonyDone() {
        return config.getBoolean("settings.ceremony-already-done", false);
    }

    public void setCeremonyDone(boolean done) {
        config.set("settings.ceremony-already-done", done);
        plugin.saveConfig();
    }
}
