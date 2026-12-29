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

public class MeteorShower extends AbstractAbility {

    public MeteorShower(OblivionPowers plugin) {
        super(plugin, "universe_meteor_shower", "Meteor Shower",
                "Call down meteors on the target area",
                OblivionType.UNIVERSE, 2, 50);
    }

    @Override
    public void activate(Player player) {
        Location target = player.getTargetBlockExact(18) != null
                ? player.getTargetBlockExact(18).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(10));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 0.8f, 0.7f);

        new BukkitRunnable() {
            int meteors = 0;

            @Override
            public void run() {
                if (meteors++ >= 7) {
                    cancel();
                    return;
                }

                double ox = (Math.random() - 0.5) * 7;
                double oz = (Math.random() - 0.5) * 7;
                Location impact = target.clone().add(ox, 0, oz);

                for (int y = 10; y >= 0; y--) {
                    Location p = impact.clone().add(0, y, 0);
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(140, 50, 230), 1.3f));
                }

                impact.getWorld().playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, 0.7f, 1.2f);
                impact.getWorld().spawnParticle(Particle.EXPLOSION, impact, 2);

                for (Entity entity : impact.getWorld().getNearbyEntities(impact, 2.8, 2.5, 2.8)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(7.0, player);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 5L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Meteor Shower!"));
    }
}
