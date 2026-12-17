package me.oblivion.powers.task;

import me.oblivion.powers.oblivion.OblivionType;

public class Task {

    private final String id;                  // Example: ASTRA_1
    private final OblivionType oblivion;
    private final int abilityNumber;          // 1, 2 or 3
    private final String displayName;
    private final String description;
    private final TaskType type;
    private final int requiredAmount;
    private final String target;              // Material name, biome, structure, etc (optional)

    public Task(String id, OblivionType oblivion, int abilityNumber, String displayName,
                String description, TaskType type, int requiredAmount, String target) {
        this.id = id;
        this.oblivion = oblivion;
        this.abilityNumber = abilityNumber;
        this.displayName = displayName;
        this.description = description;
        this.type = type;
        this.requiredAmount = requiredAmount;
        this.target = target;
    }

    public String getId() {
        return id;
    }

    public OblivionType getOblivion() {
        return oblivion;
    }

    public int getAbilityNumber() {
        return abilityNumber;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public TaskType getType() {
        return type;
    }

    public int getRequiredAmount() {
        return requiredAmount;
    }

    public String getTarget() {
        return target;
    }
}
