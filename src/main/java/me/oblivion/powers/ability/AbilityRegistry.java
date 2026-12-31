package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.impl.*;
import me.oblivion.powers.oblivion.OblivionType;

import java.util.*;

public class AbilityRegistry {

    private static final Map<String, Ability> byId = new HashMap<>();
    private static final Map<OblivionType, List<Ability>> byType = new HashMap<>();

    public static void registerAll(OblivionPowers plugin) {
        byId.clear();
        byType.clear();

        // ===== ASTRA =====
        register(new CosmicImpact(plugin));
        register(new DripstoneOrbit(plugin));
        register(new Starfall(plugin));
        register(new Supernova(plugin));

        // ===== STRENGTH =====
        register(new WeaponOverdrive(plugin));
        register(new AutoCritical(plugin));
        register(new Berserk(plugin));
        register(new TitanSmash(plugin));

        // ===== TIME =====
        register(new TimeEcho(plugin));
        register(new TimeSlow(plugin));
        register(new TemporalShift(plugin));
        register(new TimeDomain(plugin));

        // ===== LIGHTNING =====
        register(new ChainLightning(plugin));
        register(new ThunderStrike(plugin));
        register(new StaticField(plugin));
        register(new ThunderGod(plugin));

        // ===== SPEED =====
        register(new Dash(plugin));
        register(new SonicStrike(plugin));
        register(new AfterImage(plugin));
        register(new VelocityBurst(plugin));

        // ===== VOID =====
        register(new VoidPull(plugin));
        register(new ShadowStep(plugin));
        register(new BlackHole(plugin));
        register(new EventHorizon(plugin));

        // ===== FROST =====
        register(new IceSpike(plugin));
        register(new FrostBite(plugin));
        register(new Blizzard(plugin));
        register(new AbsoluteZero(plugin));

        // ===== NATURE =====
        register(new NatureRoots(plugin));
        register(new VineWhip(plugin));
        register(new NatureBurst(plugin));
        register(new Overgrowth(plugin));

        // ===== BLOOD =====
        register(new BloodBurst(plugin));
        register(new LifeDrain(plugin));
        register(new BloodRage(plugin));
        register(new BloodDominion(plugin));

        // ===== UNIVERSE =====
        register(new GalaxyBeam(plugin));
        register(new MeteorShower(plugin));
        register(new UniverseRift(plugin));
        register(new CosmicCollapse(plugin));
    }

    private static void register(Ability ability) {
        byId.put(ability.getId().toLowerCase(), ability);
        byType.computeIfAbsent(ability.getOblivionType(), k -> new ArrayList<>()).add(ability);
    }

    public static Ability getById(String id) {
        if (id == null) return null;
        return byId.get(id.toLowerCase());
    }

    public static List<Ability> getByType(OblivionType type) {
        return byType.getOrDefault(type, Collections.emptyList());
    }

    public static List<String> getAllIds() {
        return new ArrayList<>(byId.keySet());
    }

    public static Collection<Ability> getAll() {
        return byId.values();
    }
}
