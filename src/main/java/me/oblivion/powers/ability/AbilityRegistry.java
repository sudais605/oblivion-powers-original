package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.impl.AutoCritical;
import me.oblivion.powers.ability.impl.CosmicImpact;
import me.oblivion.powers.ability.impl.Dash;
import me.oblivion.powers.oblivion.OblivionType;

import java.util.*;

public class AbilityRegistry {

    private static final Map<String, Ability> BY_ID = new HashMap<>();
    private static final Map<OblivionType, Map<Integer, Ability>> BY_OBLIVION = new EnumMap<>(OblivionType.class);

    public static void registerAll(OblivionPowers plugin) {
        // Currently implemented abilities only
        register(new CosmicImpact(plugin));   // Astra 1
        register(new AutoCritical(plugin));   // Strength 1
        register(new Dash(plugin));           // Speed 1

        // Baaki abilities next steps me add hongi
    }

    private static void register(Ability ability) {
        BY_ID.put(ability.getId(), ability);
        BY_OBLIVION
                .computeIfAbsent(ability.getOblivion(), k -> new HashMap<>())
                .put(ability.getAbilityNumber(), ability);
    }

    public static Ability getAbility(String id) {
        return BY_ID.get(id);
    }

    public static Ability getAbility(OblivionType type, int number) {
        Map<Integer, Ability> map = BY_OBLIVION.get(type);
        if (map == null) return null;
        return map.get(number);
    }
}
