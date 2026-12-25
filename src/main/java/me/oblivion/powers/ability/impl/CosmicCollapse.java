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

public class CosmicCollapse extends AbstractAbility {

    public CosmicCollapse(OblivionPowers plugin) {
        super(plugin, "universe_cosmic_collapse", "Cosmic Collapse",
                "Collapse the space around enemies, dealing massive damage",
                OblivionType.UNIVERSE, 4, 110);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(14) != null
                ? player.getTargetBlockExact(14).getLocation().add(0.5, 1.2, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(9));

        player.getWorld().playSound(center, Sound.BLOCK_END_PORTAL_SPAWN, 1.1f, 0.5f);
        player.getWorld().playSound(center, Sound.ENTITY_WITHER_SPAWN, 0.6f, 1.4f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 50) {
                    // Final collapse
                    center.getWorld().spawnParticle(Particle.EXPLOSION, center, 5);
                    center.getWorld().spawnParticle(Particle.END_ROD, center, 50, 1.5, 1.5, 1.5, 0.1);
                    center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.3f, 0.5f);

                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 5, 6)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.damage(18.0, player);
                            Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(-1.2).setY(0.5);
                            living.setVelocity(knock);
                        }
                    }
                    cancel();
                    return;
                }

                // Pull + particles
                double radius = 6.0 - (ticks * 0.08);
                for (int i = 0; i < 16; i++) {
                    double angle = (ticks * 0.3) + (i * Math.PI / 8);
                    Location p = center.clone().add(Math.cos(angle) * radius, Math.random() * 2, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(120, 40, 220), 1.4f));
                }

                if (ticks % 5 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 7, 4, 7)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.4);
                            living.setVelocity(living.getVelocity().add(pull));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5§lCOSMIC COLLAPSE!"));
    }
}
