package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class MeteorShower extends AbstractAbility {

    public MeteorShower(OblivionPowers plugin) {
        super(plugin, "universe_meteor_shower", "Meteor Shower",
                "Multiple cosmic meteors fall on a selected area",
                OblivionType.UNIVERSE, 2, 65);
    }

    @Override
    public void activate(Player player) {
        Location target = player.getTargetBlockExact(20) != null
                ? player.getTargetBlockExact(20).getLocation().add(0.5, 0, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(14));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 0.6f, 0.5f);

        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count++ >= 7) {
                    cancel();
                    return;
                }

                Location spawn = target.clone().add((Math.random() - 0.5) * 8, 14 + Math.random() * 3, (Math.random() - 0.5) * 8);

                new BukkitRunnable() {
                    Location current = spawn.clone();
                    int steps = 0;

                    @Override
                    public void run() {
                        if (steps++ > 22 || current.getY() <= target.getY() + 0.5) {
                            current.getWorld().spawnParticle(Particle.EXPLOSION, current, 2);
                            current.getWorld().spawnParticle(Particle.DUST, current, 20, 0.6, 0.4, 0.6, 0,
                                    new Particle.DustOptions(Color.fromRGB(140, 30, 255), 1.4f));
                            current.getWorld().playSound(current, Sound.ENTITY_GENERIC_EXPLODE, 0.7f, 1.2f);

                            for (Entity entity : current.getWorld().getNearbyEntities(current, 2.8, 2.5, 2.8)) {
                                if (entity instanceof LivingEntity living && entity != player) {
                                    living.damage(7.5, player);
                                }
                            }
                            cancel();
                            return;
                        }

                        current.add(0, -0.65, 0);
                        current.getWorld().spawnParticle(Particle.DUST, current, 3, 0.1, 0.1, 0.1, 0,
                                new Particle.DustOptions(Color.fromRGB(160, 50, 255), 1.2f));
                        current.getWorld().spawnParticle(Particle.END_ROD, current, 1, 0, 0, 0, 0);
                    }
                }.runTaskTimer(plugin, 0L, 1L);
            }
        }.runTaskTimer(plugin, 0L, 5L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dMeteor Shower!"));
    }
}
