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
import org.bukkit.entity.Snowball;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class FrostBolt extends AbstractAbility {

    public FrostBolt(OblivionPowers plugin) {
        super(plugin, "frost_bolt", "Frost Bolt",
                "Fire a freezing projectile",
                OblivionType.FROST, 1, 25);
    }

    @Override
    public void activate(Player player) {
        Snowball bolt = player.launchProjectile(Snowball.class);
        bolt.setGravity(true);
        bolt.setVelocity(player.getLocation().getDirection().multiply(1.7));
        bolt.setGlowing(true);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 35 || bolt.isDead() || !bolt.isValid()) {
                    cancel();
                    return;
                }

                Location loc = bolt.getLocation();
                loc.getWorld().spawnParticle(Particle.SNOWFLAKE, loc, 4, 0.1, 0.1, 0.1, 0.02);
                loc.getWorld().spawnParticle(Particle.DUST, loc, 1, 0.05, 0.05, 0.05, 0,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 230, 255), 1.1f));

                for (Entity entity : loc.getWorld().getNearbyEntities(loc, 1.1, 1.1, 1.1)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(7.5, player);
                        living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 3, 2));
                        living.getWorld().playSound(living.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.9f, 1.3f);
                        living.getWorld().spawnParticle(Particle.SNOWFLAKE, living.getLocation().add(0, 1, 0), 20, 0.4, 0.5, 0.4, 0.05);
                        bolt.remove();
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_SNOWBALL_THROW, 1f, 0.7f);
        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bFrost Bolt!"));
    }
}
