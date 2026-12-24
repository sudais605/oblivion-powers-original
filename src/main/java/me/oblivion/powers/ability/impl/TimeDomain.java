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

public class TimeDomain extends AbstractAbility {

    public TimeDomain(OblivionPowers plugin) {
        super(plugin, "time_domain", "Time Domain",
                "Create a temporary area where enemy movement is heavily slowed",
                OblivionType.TIME, 4, 95);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        player.getWorld().playSound(center, Sound.BLOCK_BEACON_ACTIVATE, 1f, 0.6f);
        player.getWorld().playSound(center, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.9f, 0.7f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 120) { // 6 seconds
                    cancel();
                    return;
                }

                // Domain particles
                for (int i = 0; i < 12; i++) {
                    double angle = (ticks * 0.15) + (i * Math.PI / 6);
                    double x = Math.cos(angle) * 6.5;
                    double z = Math.sin(angle) * 6.5;
                    Location p = center.clone().add(x, 0.3, z);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(80, 180, 255), 1.3f));
                }

                if (ticks % 10 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6.5, 4, 6.5)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 4));
                            living.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 30, 2));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§b§lTIME DOMAIN!"));
    }
}
