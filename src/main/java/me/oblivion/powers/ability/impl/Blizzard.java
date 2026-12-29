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
                "Create a freezing storm around you",
                OblivionType.FROST, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_PLAYER_HURT_FREEZE, 1f, 0.6f);
        player.getWorld().playSound(center, Sound.WEATHER_RAIN_ABOVE, 0.8f, 0.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 100) { // 5 seconds
                    cancel();
                    return;
                }

                for (int i = 0; i < 20; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = Math.random() * 6.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, Math.random() * 3, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p, 2, 0.1, 0.1, 0.1, 0.02);
                }

                if (ticks % 10 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6.5, 4, 6.5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 2));
                            living.damage(2.5, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bBlizzard!"));
    }
}
