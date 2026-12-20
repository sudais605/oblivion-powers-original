package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class BlackHole extends AbstractAbility {

    public BlackHole(OblivionPowers plugin) {
        super(plugin, "void_black_hole", "Black Hole",
                "Create a temporary black hole pulling nearby enemies towards its centre",
                OblivionType.VOID, 2, 65);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(15) != null
                ? player.getTargetBlockExact(15).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(8)).add(0, 1, 0);

        player.getWorld().playSound(center, Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.8f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60) { // 3 seconds
                    center.getWorld().spawnParticle(Particle.EXPLOSION, center, 2);
                    cancel();
                    return;
                }

                // Particles
                center.getWorld().spawnParticle(Particle.SQUID_INK, center, 12, 0.6, 0.6, 0.6, 0.02);
                center.getWorld().spawnParticle(Particle.PORTAL, center, 20, 0.8, 0.8, 0.8, 0.05);

                // Pull entities
                for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 4, 6)) {
                    if (entity instanceof LivingEntity living && entity != player) {
                        Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.35);
                        living.setVelocity(living.getVelocity().add(pull));

                        if (ticks % 10 == 0) {
                            living.damage(2.0, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Black Hole created!"));
    }
}
