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
import org.bukkit.util.Vector;

public class GalaxyBeam extends AbstractAbility {

    public GalaxyBeam(OblivionPowers plugin) {
        super(plugin, "universe_galaxy_beam", "Galaxy Beam",
                "Fire a cosmic beam at an enemy",
                OblivionType.UNIVERSE, 1, 40);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        for (int i = 1; i <= 18; i++) {
            Location point = eye.clone().add(dir.clone().multiply(i * 0.9));
            point.getWorld().spawnParticle(Particle.DUST, point, 2, 0.05, 0.05, 0.05, 0,
                    new Particle.DustOptions(Color.fromRGB(120, 40, 255), 1.2f));
            point.getWorld().spawnParticle(Particle.END_ROD, point, 1, 0, 0, 0, 0);
        }

        Location end = eye.clone().add(dir.multiply(16));
        for (Entity entity : player.getWorld().getNearbyEntities(end, 2.8, 2.5, 2.8)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(9.5, player);
            }
        }

        player.getWorld().playSound(eye, Sound.ENTITY_EVOKER_CAST_SPELL, 1f, 0.7f);
        player.getWorld().playSound(eye, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.8f, 1.3f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dGalaxy Beam!"));
    }
}
