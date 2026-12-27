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
import org.bukkit.entity.Snowball;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class CosmicImpact extends AbstractAbility {

    public CosmicImpact(OblivionPowers plugin) {
        super(plugin, "astra_cosmic_impact", "Cosmic Impact",
                "Fire a cosmic projectile",
                OblivionType.ASTRA, 1, 25);
    }

    @Override
    public void activate(Player player) {
        Snowball projectile = player.launchProjectile(Snowball.class);
        projectile.setGravity(false);
        projectile.setVelocity(player.getLocation().getDirection().multiply(1.8));
        projectile.setGlowing(true);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 40 || projectile.isDead() || !projectile.isValid()) {
                    cancel();
                    return;
                }

                Location loc = projectile.getLocation();
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 2, 0.05, 0.05, 0.05, 0.01);
                loc.getWorld().spawnParticle(Particle.DUST, loc, 1, 0.05, 0.05, 0.05, 0,
                        new Particle.DustOptions(Color.fromRGB(180, 50, 255), 1.1f));

                for (Entity entity : loc.getWorld().getNearbyEntities(loc, 1.2, 1.2, 1.2)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(8.0, player);
                        living.getWorld().playSound(living.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.7f, 1.4f);
                        living.getWorld().spawnParticle(Particle.EXPLOSION, living.getLocation().add(0, 1, 0), 2);
                        projectile.remove();
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_PEARL_THROW, 0.8f, 0.6f);
        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dCosmic Impact!"));
    }
}
