package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class FrostBolt extends AbstractAbility {

    public FrostBolt(OblivionPowers plugin) {
        super(plugin, "frost_frost_bolt", "Frost Bolt",
                "Fire an ice projectile that slows enemies",
                OblivionType.FROST, 1, 30);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        Snowball bolt = player.launchProjectile(Snowball.class);
        bolt.setVelocity(dir.multiply(1.7));
        bolt.setGravity(false);
        bolt.setGlowing(true);

        // Trail + hit detection
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (bolt.isDead() || ticks++ > 35) {
                    cancel();
                    return;
                }

                Location loc = bolt.getLocation();
                loc.getWorld().spawnParticle(Particle.SNOWFLAKE, loc, 4, 0.1, 0.1, 0.1, 0.01);
                loc.getWorld().spawnParticle(Particle.DUST, loc, 2,
                        new Particle.DustOptions(Color.fromRGB(150, 220, 255), 1.1f));

                // Manual hit check
                loc.getWorld().getNearbyEntities(loc, 1.2, 1.2, 1.2).forEach(entity -> {
                    if (entity instanceof org.bukkit.entity.LivingEntity living && entity != player && !(entity instanceof Snowball)) {
                        living.damage(6.0, player);
                        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 2));
                        living.getWorld().spawnParticle(Particle.SNOWFLAKE, living.getLocation().add(0, 1, 0), 20, 0.4, 0.5, 0.4, 0.05);
                        living.getWorld().playSound(living.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.8f, 1.3f);
                        bolt.remove();
                        cancel();
                    }
                });
            }
        }.runTaskTimer(plugin, 0L, 1L);

        player.getWorld().playSound(eye, Sound.ENTITY_SNOWBALL_THROW, 1f, 0.7f);
        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bFrost Bolt!"));
    }
}
