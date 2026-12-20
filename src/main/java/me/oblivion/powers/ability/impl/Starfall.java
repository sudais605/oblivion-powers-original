package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Starfall extends AbstractAbility {

    public Starfall(OblivionPowers plugin) {
        super(plugin, "astra_starfall", "Starfall",
                "Multiple cosmic projectiles fall on a selected area",
                OblivionType.ASTRA, 3, 60);
    }

    @Override
    public void activate(Player player) {
        Location target = player.getTargetBlockExact(20) != null
                ? player.getTargetBlockExact(20).getLocation().add(0.5, 0, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(12));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1f, 0.6f);

        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count++ >= 8) {
                    cancel();
                    return;
                }

                Location spawn = target.clone().add(
                        (Math.random() - 0.5) * 6,
                        12 + Math.random() * 4,
                        (Math.random() - 0.5) * 6
                );

                // Visual falling particle
                new BukkitRunnable() {
                    Location current = spawn.clone();
                    int steps = 0;

                    @Override
                    public void run() {
                        if (steps++ > 25 || current.getY() <= target.getY()) {
                            // Impact
                            current.getWorld().spawnParticle(Particle.EXPLOSION, current, 2);
                            current.getWorld().spawnParticle(Particle.END_ROD, current, 15, 0.4, 0.4, 0.4, 0.05);
                            current.getWorld().playSound(current, Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 1.4f);

                            // Damage nearby entities
                            current.getWorld().getNearbyEntities(current, 2.5, 2.5, 2.5).forEach(entity -> {
                                if (entity instanceof org.bukkit.entity.LivingEntity living && entity != player) {
                                    living.damage(6.0, player);
                                }
                            });
                            cancel();
                            return;
                        }

                        current.add(0, -0.55, 0);
                        current.getWorld().spawnParticle(Particle.DUST, current, 3,
                                new Particle.DustOptions(Color.fromRGB(170, 40, 255), 1.3f));
                        current.getWorld().spawnParticle(Particle.END_ROD, current, 1, 0, 0, 0, 0);
                    }
                }.runTaskTimer(plugin, 0L, 1L);
            }
        }.runTaskTimer(plugin, 0L, 4L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dStarfall incoming!"));
    }
}
