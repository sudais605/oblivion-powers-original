package me.oblivion.powers.oblivion;

import org.bukkit.Material;

public enum OblivionType {

    ASTRA("Astra", "Cosmic Power", Material.AMETHYST_SHARD),
    STRENGTH("Strength", "Combat Power", Material.NETHERITE_SCRAP),
    TIME("Time", "Time Manipulation", Material.CLOCK),
    LIGHTNING("Lightning", "Electric Power", Material.BREEZE_ROD),
    SPEED("Speed", "Movement Power", Material.FEATHER),
    VOID("Void", "Gravity Power", Material.ECHO_SHARD),
    FROST("Frost", "Ice Power", Material.BLUE_ICE),
    NATURE("Nature", "Nature Power", Material.MOSS_BLOCK),
    BLOOD("Blood", "Blood Power", Material.PHANTOM_MEMBRANE),
    UNIVERSE("Universe", "Universal Power", Material.HEART_OF_THE_SEA);

    private final String displayName;
    private final String description;
    private final Material defaultMaterial;

    OblivionType(String displayName, String description, Material defaultMaterial) {
        this.displayName = displayName;
        this.description = description;
        this.defaultMaterial = defaultMaterial;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Material getDefaultMaterial() {
        return defaultMaterial;
    }

    public static OblivionType fromString(String name) {
        if (name == null) return null;
        try {
            return OblivionType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
