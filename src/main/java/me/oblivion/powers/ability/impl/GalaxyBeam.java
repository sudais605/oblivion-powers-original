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
import org.bukkit.util.Vector;

public class GalaxyBeam extends AbstractAbility {

    public GalaxyBeam(OblivionPowers plugin) {
        super(plugin, "universe_galaxy_beam", "Galaxy Beam",
                "Fire a powerful cosmic beam",
                OblivionType.UNIVERSE, 1, 35);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 0.7f, 1.4f);

        for (int i = 1; i <= 15; i++) {
            Location point = eye.clone().add(direction.clone().multiply(i * 1.1));
            point.getWorld().spawnParticle(Particle.END_ROD, point, 2, 0.05, 0.05, 0.05, 0.01);
            point.getWorld().spawnParticle(Particle.DUST, point, 1, 0.05, 0.05, 0.05, 0,
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(120, 40, 220), 1.2f));

            for (Entity entity : point.getWorld().getNearbyEntities(point, 1.0, 1.0, 1.0)) {
                if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                    living.damage(9.0, player);
                }
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Galaxy Beam!"));
    }
}
