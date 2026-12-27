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

public class Starfall extends AbstractAbility {

    public Starfall(OblivionPowers plugin) {
        super(plugin, "astra_starfall", "Starfall",
                "Stars rain down on the target area",
                OblivionType.ASTRA, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location target = player.getTargetBlockExact(20) != null
                ? player.getTargetBlockExact(20).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(12));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 0.9f, 1.2f);

        new BukkitRunnable() {
            int stars = 0;

            @Override
            public void run() {
                if (stars++ >= 8) {
                    cancel();
                    return;
                }

                double ox = (Math.random() - 0.5) * 6;
                double oz = (Math.random() - 0.5) * 6;
                Location impact = target.clone().add(ox, 0, oz);

                // Falling visual
                for (int y = 8; y >= 0; y--) {
                    Location p = impact.clone().add(0, y, 0);
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(Color.fromRGB(200, 100, 255), 1.2f));
                }

                impact.getWorld().playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 1.5f);
                impact.getWorld().spawnParticle(Particle.EXPLOSION, impact, 1);

                for (Entity entity : impact.getWorld().getNearbyEntities(impact, 2.5, 2.5, 2.5)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(6.5, player);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dStarfall!"));
    }
}
