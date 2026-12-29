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

public class UniverseRift extends AbstractAbility {

    public UniverseRift(OblivionPowers plugin) {
        super(plugin, "universe_rift", "Universe Rift",
                "Open a rift that pulls enemies",
                OblivionType.UNIVERSE, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(12) != null
                ? player.getTargetBlockExact(12).getLocation().add(0.5, 1.2, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(8));

        player.getWorld().playSound(center, Sound.BLOCK_END_PORTAL_SPAWN, 0.9f, 0.7f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 70) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 14; i++) {
                    double angle = (ticks * 0.25) + (i * Math.PI / 7);
                    double radius = 4.0;
                    Location p = center.clone().add(Math.cos(angle) * radius, Math.random() * 2, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.PORTAL, p, 1, 0, 0, 0, 0);
                }

                if (ticks % 5 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 5.5, 3.5, 5.5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.45);
                            living.setVelocity(living.getVelocity().add(pull));
                            if (ticks % 15 == 0) living.damage(2.5, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Universe Rift!"));
    }
}
