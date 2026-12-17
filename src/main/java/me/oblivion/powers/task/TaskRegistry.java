package me.oblivion.powers.task;

import me.oblivion.powers.oblivion.OblivionType;

import java.util.*;

public class TaskRegistry {

    private static final Map<String, Task> TASKS = new LinkedHashMap<>();
    private static final Map<OblivionType, List<Task>> BY_OBLIVION = new EnumMap<>(OblivionType.class);

    static {
        // ===================== ASTRA =====================
        register(new Task("ASTRA_1", OblivionType.ASTRA, 1,
                "Cosmic Explorer",
                "Discover 5 different biomes & Explore 3 rare structures",
                TaskType.CUSTOM, 1, null)); // Multi-part handled specially

        register(new Task("ASTRA_2", OblivionType.ASTRA, 2,
                "Crystal Collector",
                "Collect 64 Amethyst Shards, 32 Dripstones & 16 Diamonds",
                TaskType.CUSTOM, 1, null));

        register(new Task("ASTRA_3", OblivionType.ASTRA, 3,
                "Star Warrior",
                "Win against 6 different players",
                TaskType.KILL_PLAYERS, 6, null));

        // ===================== STRENGTH =====================
        register(new Task("STRENGTH_1", OblivionType.STRENGTH, 1,
                "Monster Slayer",
                "Defeat 500 hostile mobs",
                TaskType.KILL_MOBS, 500, null));

        register(new Task("STRENGTH_2", OblivionType.STRENGTH, 2,
                "Combo Master",
                "Complete 10 successful combos",
                TaskType.COMPLETE_COMBO, 10, null));

        register(new Task("STRENGTH_3", OblivionType.STRENGTH, 3,
                "Warlord",
                "Deal 3000 damage & Collect 3 Netherite Ingots",
                TaskType.CUSTOM, 1, null));

        // ===================== TIME =====================
        register(new Task("TIME_1", OblivionType.TIME, 1,
                "Ancient Seeker",
                "Explore 3 Ancient Cities",
                TaskType.EXPLORE_STRUCTURE, 3, "ANCIENT_CITY"));

        register(new Task("TIME_2", OblivionType.TIME, 2,
                "Temporal Fighter",
                "Complete combat challenge against 5 different players",
                TaskType.KILL_PLAYERS, 5, null));

        register(new Task("TIME_3", OblivionType.TIME, 3,
                "Echo Master",
                "Explore 5 Ancient Cities & Collect 32 Echo Shards",
                TaskType.CUSTOM, 1, null));

        // ===================== SPEED =====================
        register(new Task("SPEED_1", OblivionType.SPEED, 1,
                "Long Runner",
                "Travel 10,000 blocks",
                TaskType.TRAVEL_BLOCKS, 10000, null));

        register(new Task("SPEED_2", OblivionType.SPEED, 2,
                "Biome Sprinter",
                "Sprint 2,000 blocks in 5 different biomes",
                TaskType.CUSTOM, 1, null));

        register(new Task("SPEED_3", OblivionType.SPEED, 3,
                "Velocity Champion",
                "Win against 6 different players & Sprint 5,000 blocks",
                TaskType.CUSTOM, 1, null));

        // ===================== LIGHTNING =====================
        register(new Task("LIGHTNING_1", OblivionType.LIGHTNING, 1,
                "Storm Starter",
                "Defeat 150 hostile mobs & Collect 32 Copper Ingots",
                TaskType.CUSTOM, 1, null));

        register(new Task("LIGHTNING_2", OblivionType.LIGHTNING, 2,
                "Thunder Born",
                "Experience 5 thunderstorms & Win against 3 different players",
                TaskType.CUSTOM, 1, null));

        register(new Task("LIGHTNING_3", OblivionType.LIGHTNING, 3,
                "God of Thunder",
                "Defeat 5 different players",
                TaskType.KILL_PLAYERS, 5, null));

        // ===================== VOID =====================
        register(new Task("VOID_1", OblivionType.VOID, 1,
                "Void Walker",
                "Travel 5,000 blocks & Explore 3 Ancient Cities",
                TaskType.CUSTOM, 1, null));

        register(new Task("VOID_2", OblivionType.VOID, 2,
                "Crystal Void",
                "Collect 64 End Crystals",
                TaskType.COLLECT_ITEM, 64, "END_CRYSTAL"));

        register(new Task("VOID_3", OblivionType.VOID, 3,
                "Black Hole",
                "Win against 8 different players & Collect 10 Netherite Ingots",
                TaskType.CUSTOM, 1, null));

        // ===================== FROST =====================
        register(new Task("FROST_1", OblivionType.FROST, 1,
                "Ice Gatherer",
                "Collect 256 Snowballs & 64 Packed Ice",
                TaskType.CUSTOM, 1, null));

        register(new Task("FROST_2", OblivionType.FROST, 2,
                "Frozen Peaks",
                "Explore 3 Frozen Peaks, Collect 128 Ice & 32 Blue Ice",
                TaskType.CUSTOM, 1, null));

        register(new Task("FROST_3", OblivionType.FROST, 3,
                "Winter King",
                "Win against 10 different players & Summon 5 Snow Golems",
                TaskType.CUSTOM, 1, null));

        // ===================== NATURE =====================
        register(new Task("NATURE_1", OblivionType.NATURE, 1,
                "Forest Keeper",
                "Collect 500 Oak Logs & 200 Vines",
                TaskType.CUSTOM, 1, null));

        register(new Task("NATURE_2", OblivionType.NATURE, 2,
                "Nature's Blessing",
                "Discover 5 different forests & Collect 64 Golden Apples",
                TaskType.CUSTOM, 1, null));

        register(new Task("NATURE_3", OblivionType.NATURE, 3,
                "World Tree",
                "Win against 10 different players & Collect 1,000 Leaves",
                TaskType.CUSTOM, 1, null));

        // ===================== BLOOD =====================
        register(new Task("BLOOD_1", OblivionType.BLOOD, 1,
                "Bloodthirsty",
                "Defeat 300 hostile mobs",
                TaskType.KILL_MOBS, 300, null));

        register(new Task("BLOOD_2", OblivionType.BLOOD, 2,
                "Blood Ritual",
                "Win against 10 different players & Collect 64 Golden Apples",
                TaskType.CUSTOM, 1, null));

        register(new Task("BLOOD_3", OblivionType.BLOOD, 3,
                "Vampire Lord",
                "Win against 10 different players & Collect 10 Netherite Ingots",
                TaskType.CUSTOM, 1, null));

        // ===================== UNIVERSE =====================
        register(new Task("UNIVERSE_1", OblivionType.UNIVERSE, 1,
                "Ocean Explorer",
                "Explore 5 Ocean Monuments & Travel 5,000 blocks",
                TaskType.CUSTOM, 1, null));

        register(new Task("UNIVERSE_2", OblivionType.UNIVERSE, 2,
                "Temple Raider",
                "Explore 2 Desert Temples, 2 Jungle Temples, 1 Trail Ruins & Collect 5 Netherite Ingots",
                TaskType.CUSTOM, 1, null));

        register(new Task("UNIVERSE_3", OblivionType.UNIVERSE, 3,
                "Cosmic Overlord",
                "Win against 12 different players, Collect 64 Diamond Blocks, 45 Gold Blocks & 5 Netherite Blocks",
                TaskType.CUSTOM, 1, null));
    }

    private static void register(Task task) {
        TASKS.put(task.getId(), task);
        BY_OBLIVION.computeIfAbsent(task.getOblivion(), k -> new ArrayList<>()).add(task);
    }

    public static Task getTask(String id) {
        return TASKS.get(id);
    }

    public static List<Task> getTasks(OblivionType type) {
        return BY_OBLIVION.getOrDefault(type, Collections.emptyList());
    }

    public static Collection<Task> getAllTasks() {
        return TASKS.values();
    }

    public static String getTaskId(OblivionType type, int abilityNumber) {
        return type.name() + "_" + abilityNumber;
    }
}
