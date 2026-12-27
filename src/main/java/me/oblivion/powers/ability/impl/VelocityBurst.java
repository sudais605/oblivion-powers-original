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

public class VelocityBurst extends AbstractAbility {

    public VelocityBurst(OblivionPowers plugin) {
        super(plugin, "speed_velocity_burst", "Velocity Burst",
                "A massive speed dash that damages everything in your path",
                OblivionType.SPEED, 4, 80);
    }

    @Override
    public void activate(Player player) {
        Vector direction = player.getLocation().getDirection().normalize().multiply(2.8);
        direction.setY(Math.max(0.25, direction.getY()));

        player.setVelocity(direction);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.2f, 0.7f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.9f, 1.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 12 || !player.isOnline()) {
                    cancel();
                    return;
                }

                Location loc = player.getLocation().add(0, 1, 0);
                loc.getWorld().spawnParticle(Particle.CLOUD, loc, 12, 0.4, 0.3, 0.4, 0.05);
                loc.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc, 2);

                for (Entity entity : player.getNearbyEntities(2.2, 1.8, 2.2)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(7.5, player);
                        living.setVelocity(direction.clone().multiply(0.6).setY(0.4));
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§b§lVELOCITY BURST!"));
    }
}
