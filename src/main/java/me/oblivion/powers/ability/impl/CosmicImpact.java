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
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class CosmicImpact extends AbstractAbility {

    public CosmicImpact(OblivionPowers plugin) {
        super(plugin, "astra_cosmic_impact", "Cosmic Impact",
                "Fire a cosmic projectile that deals damage on impact",
                OblivionType.ASTRA, 1, 35);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        Snowball projectile = player.launchProjectile(Snowball.class);
        projectile.setVelocity(dir.multiply(1.8));
        projectile.setGravity(false);
        projectile.setGlowing(true);

        // Cosmic trail
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (projectile.isDead() || ticks++ > 40) {
                    cancel();
                    return;
                }
                Location loc = projectile.getLocation();
                loc.getWorld().spawnParticle(Particle.DUST, loc, 3,
                        new Particle.DustOptions(Color.fromRGB(180, 50, 255), 1.2f));
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 1, 0, 0, 0, 0);
            }
        }.runTaskTimer(plugin, 0L, 1L);

        player.getWorld().playSound(eye, Sound.ENTITY_EVOKER_CAST_SPELL, 0.8f, 1.4f);
        startCooldown(player);
    }
}
