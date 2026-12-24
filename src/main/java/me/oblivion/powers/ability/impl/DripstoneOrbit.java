package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class DripstoneOrbit extends AbstractAbility {

    // Player UUID → list of orbiting armorstands
    private static final Map<UUID, List<ArmorStand>> activeOrbits = new HashMap<>();
    private static final Map<UUID, BukkitRunnable> orbitTasks = new HashMap<>();

    public DripstoneOrbit(OblivionPowers plugin) {
        super(plugin, "astra_dripstone_orbit", "Dripstone Orbit",
                "Five dripstones orbit. Left-click to shoot the aligned one.",
                OblivionType.ASTRA, 2, 45);
    }

    @Override
    public void activate(Player player) {
        // Remove old orbit if exists
        clearOrbit(player);

        List<ArmorStand> dripstones = new ArrayList<>();
        Location base = player.getLocation().add(0, 1.4, 0); // eye height level

        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72);
            Location loc = base.clone().add(Math.cos(angle) * 1.3, 0, Math.sin(angle) * 1.3);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.setInvulnerable(true);
                as.getEquipment().setHelmet(new ItemStack(Material.POINTED_DRIPSTONE));
            });
            dripstones.add(stand);
        }

        activeOrbits.put(player.getUniqueId(), dripstones);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_DRIPSTONE_BLOCK_PLACE, 1f, 0.9f);

        // Slow orbit task
        BukkitRunnable task = new BukkitRunnable() {
            double rotation = 0;

            @Override
            public void run() {
                if (!player.isOnline() || !activeOrbits.containsKey(player.getUniqueId())) {
                    clearOrbit(player);
                    cancel();
                    return;
                }

                List<ArmorStand> list = activeOrbits.get(player.getUniqueId());
                if (list == null || list.isEmpty()) {
                    clearOrbit(player);
                    cancel();
                    return;
                }

                rotation += 0.07; // slow orbit
                Location center = player.getLocation().add(0, 1.4, 0);

                for (int i = 0; i < list.size(); i++) {
                    ArmorStand stand = list.get(i);
                    if (!stand.isValid()) continue;

                    double angle = rotation + Math.toRadians(i * (360.0 / list.size()));
                    Location newLoc = center.clone().add(Math.cos(angle) * 1.3, 0, Math.sin(angle) * 1.3);
                    stand.teleport(newLoc);
                }
            }
        };

        task.runTaskTimer(plugin, 0L, 1L);
        orbitTasks.put(player.getUniqueId(), task);

        // Auto remove after 20 seconds if not used
        new BukkitRunnable() {
            @Override
            public void run() {
                clearOrbit(player);
            }
        }.runTaskLater(plugin, 20 * 20);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dDripstone Orbit ready! Left-click to shoot."));
    }

    // Called from AbilityListener on left click
    public static void tryShoot(Player player) {
        List<ArmorStand> list = activeOrbits.get(player.getUniqueId());
        if (list == null || list.isEmpty()) return;

        // Find the dripstone most aligned with player's look direction
        Location eye = player.getEyeLocation();
        Vector look = eye.getDirection().normalize();

        ArmorStand best = null;
        double bestDot = -1;

        for (ArmorStand stand : list) {
            if (!stand.isValid()) continue;
            Vector toStand = stand.getLocation().toVector().subtract(eye.toVector()).normalize();
            double dot = look.dot(toStand);
            if (dot > bestDot) {
                bestDot = dot;
                best = stand;
            }
        }

        if (best == null || bestDot < 0.82) { // must be reasonably aligned
            return;
        }

        // Shoot it
        Location start = best.getLocation().clone();
        Vector direction = look.clone().multiply(1.9);

        best.remove();
        list.remove(best);

        // Projectile visual + damage
        new BukkitRunnable() {
            Location current = start.clone();
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 25) {
                    cancel();
                    return;
                }

                current.add(direction.clone().multiply(0.55));
                current.getWorld().spawnParticle(Particle.CRIT, current, 4, 0.05, 0.05, 0.05, 0.01);
                current.getWorld().spawnParticle(Particle.ITEM, current, 2, 0.05, 0.05, 0.05, 0.01,
                        new ItemStack(Material.POINTED_DRIPSTONE));

                // Hit check
                for (Entity entity : current.getWorld().getNearbyEntities(current, 1.1, 1.1, 1.1)) {
                    if (entity instanceof LivingEntity living && entity != player) {
                        living.damage(9.5, player);
                        living.getWorld().playSound(living.getLocation(), Sound.BLOCK_DRIPSTONE_BLOCK_BREAK, 1f, 0.8f);
                        living.getWorld().spawnParticle(Particle.ITEM, living.getLocation().add(0, 1, 0), 15, 0.3, 0.4, 0.3, 0.08,
                                new ItemStack(Material.POINTED_DRIPSTONE));
                        cancel();
                        return;
                    }
                }

                if (current.getBlock().getType().isSolid()) {
                    current.getWorld().playSound(current, Sound.BLOCK_DRIPSTONE_BLOCK_BREAK, 0.8f, 1f);
                    cancel();
                }
            }
        }.runTaskTimer(OblivionPowers.getInstance(), 0L, 1L);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 0.9f, 0.7f);

        if (list.isEmpty()) {
            clearOrbit(player);
            player.sendActionBar(net.kyori.adventure.text.Component.text("§7All dripstones used."));
        } else {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§dDripstones left: §f" + list.size()));
        }
    }

    public static void clearOrbit(Player player) {
        UUID uuid = player.getUniqueId();

        List<ArmorStand> list = activeOrbits.remove(uuid);
        if (list != null) {
            for (ArmorStand stand : list) {
                if (stand.isValid()) stand.remove();
            }
        }

        BukkitRunnable task = orbitTasks.remove(uuid);
        if (task != null) task.cancel();
    }
}
