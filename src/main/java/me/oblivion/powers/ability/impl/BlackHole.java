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
                "Create a black hole that pulls enemies",
                OblivionType.VOID, 2, 50);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(12) != null
                ? player.getTargetBlockExact(12).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(7));

        player.getWorld().playSound(center, Sound.BLOCK_END_PORTAL_SPAWN, 0.9f, 0.8f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 12; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = 3.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, Math.random() * 1.5, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.PORTAL, p, 2, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(40, 0, 70), 1.2f));
                }

                if (ticks % 4 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 5, 3, 5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.5);
                            living.setVelocity(living.getVelocity().add(pull));
                            if (ticks % 12 == 0) living.damage(2.0, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Black Hole!"));
    }
}
