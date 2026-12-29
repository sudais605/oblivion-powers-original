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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class ElectricCage extends AbstractAbility {

    public ElectricCage(OblivionPowers plugin) {
        super(plugin, "lightning_electric_cage", "Electric Cage",
                "Trap enemies in an electric cage",
                OblivionType.LIGHTNING, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 0.9f, 1.4f);
        player.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.6f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 80) {
                    cancel();
                    return;
                }

                // Cage particles
                for (int i = 0; i < 16; i++) {
                    double angle = (ticks * 0.15) + (i * Math.PI / 8);
                    double radius = 4.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, 0.3 + Math.random() * 2.2, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p, 1, 0, 0, 0, 0);
                }

                if (ticks % 8 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 4.5, 3, 4.5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 3));
                            living.damage(2.5, player);
                            living.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, living.getLocation().add(0, 1, 0), 8, 0.3, 0.4, 0.3, 0.05);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§eElectric Cage!"));
    }
}
