package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.impl.*;
import me.oblivion.powers.oblivion.OblivionType;

import java.util.*;

public class AbilityRegistry {

    private static final Map<String, Ability> BY_ID = new HashMap<>();
    private static final Map<OblivionType, Map<Integer, Ability>> BY_OBLIVION = new EnumMap<>(OblivionType.class);

    public static void registerAll(OblivionPowers plugin) {
        // ASTRA
        register(new CosmicImpact(plugin));
        register(new DripstoneOrbit(plugin));
        register(new Starfall(plugin));

        // STRENGTH
        register(new AutoCritical(plugin));
        register(new WeaponOverdrive(plugin));
        register(new Berserk(plugin));

        // TIME
        register(new TimeEcho(plugin));
        register(new TimeFreeze(plugin));
        register(new TimeReversal(plugin));

        // SPEED
        register(new Dash(plugin));
        register(new Afterimage(plugin));
        register(new SonicStrike(plugin));

        // LIGHTNING
        register(new ThunderStrike(plugin));
        register(new ChainLightning(plugin));
        register(new ElectricCage(plugin));

        // VOID
        register(new GravityPull(plugin));
        register(new BlackHole(plugin));
        register(new VoidCollapse(plugin));

        // FROST
        register(new FrostBolt(plugin));
        register(new IcePrison(plugin));
        register(new Blizzard(plugin));

        // NATURE
        register(new NatureRoots(plugin));
        register(new Regeneration(plugin));
        register(new VineWhip(plugin));

        // BLOOD
        register(new BloodMark(plugin));
        register(new BloodDrain(plugin));
        register(new BloodBurst(plugin));

        // UNIVERSE
        register(new GalaxyBeam(plugin));
        register(new MeteorShower(plugin));
        register(new UniverseRift(plugin));
        
        // 4th Abilities (Ultimates)
        register(new Supernova(plugin));
        register(new TitanSmash(plugin));
        register(new TimeDomain(plugin));
        register(new VelocityBurst(plugin));
        register(new ThunderGod(plugin));
        register(new EventHorizon(plugin));
        register(new AbsoluteZero(plugin));
        register(new Overgrowth(plugin));
        register(new BloodDominion(plugin));
        register(new CosmicCollapse(plugin));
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

    public static Collection<Ability> getAllAbilities() {
        return BY_ID.values();
    }

    public static Ability getById(String id) {
        return byId.get(id.toLowerCase());
    }

    public static List<String> getAllIds() {
        return new ArrayList<>(byId.keySet());
}
