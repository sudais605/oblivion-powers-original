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

public class Blizzard extends AbstractAbility {

    public Blizzard(OblivionPowers plugin) {
        super(plugin, "frost_blizzard", "Blizzard",
                "Create a snowstorm that slows and damages enemies",
                OblivionType.FROST, 3, 80);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        player.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.8f);
        player.getWorld().playSound(center, Sound.WEATHER_RAIN, 1f, 0.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 100) { // 5 seconds
                    cancel();
                    return;
                }

                // Snow particles
                for (int i = 0; i < 18; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = Math.random() * 7;
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;
                    Location particleLoc = center.clone().add(x, 0.2 + Math.random() * 3, z);
                    particleLoc.getWorld().spawnParticle(Particle.SNOWFLAKE, particleLoc, 1, 0, 0, 0, 0);
                }

                // Damage + slow every 10 ticks
                if (ticks % 10 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 7, 4, 7)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.damage(2.5, player);
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 2));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bBlizzard!"));
    }
}
