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

public class EventHorizon extends AbstractAbility {

    public EventHorizon(OblivionPowers plugin) {
        super(plugin, "void_event_horizon", "Event Horizon",
                "Create a powerful void that pulls and crushes enemies",
                OblivionType.VOID, 4, 100);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(12) != null
                ? player.getTargetBlockExact(12).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(8));

        player.getWorld().playSound(center, Sound.BLOCK_END_PORTAL_SPAWN, 1f, 0.7f);
        player.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 0.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 80) { // 4 seconds
                    // Final crush
                    center.getWorld().spawnParticle(Particle.EXPLOSION, center, 3);
                    center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.1f, 0.6f);

                    for (Entity entity : center.getWorld().getNearbyEntities(center, 5, 4, 5)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.damage(14.0, player);
                        }
                    }
                    cancel();
                    return;
                }

                // Pull particles
                for (int i = 0; i < 10; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = 4.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, Math.random() * 2, Math.sin(angle) * radius);
                    Vector toCenter = center.toVector().subtract(p.toVector()).normalize().multiply(0.3);
                    p.getWorld().spawnParticle(Particle.PORTAL, p, 2, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(40, 0, 60), 1.2f));
                }

                // Pull entities
                if (ticks % 4 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 4, 6)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.45);
                            living.setVelocity(living.getVelocity().add(pull));
                            if (ticks % 12 == 0) {
                                living.damage(2.5, player);
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5§lEVENT HORIZON!"));
    }
}
