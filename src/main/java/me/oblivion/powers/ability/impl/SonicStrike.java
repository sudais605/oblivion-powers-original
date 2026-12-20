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

public class SonicStrike extends AbstractAbility {

    public SonicStrike(OblivionPowers plugin) {
        super(plugin, "speed_sonic_strike", "Sonic Strike",
                "A fast attack dealing additional damage",
                OblivionType.SPEED, 3, 50);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        // Dash slightly forward
        player.setVelocity(direction.clone().multiply(1.1).setY(0.15));

        // Damage entities in front
        Location checkLoc = player.getLocation().add(direction.multiply(2.5));
        for (Entity entity : player.getWorld().getNearbyEntities(checkLoc, 2.2, 1.8, 2.2)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(9.0, player);
                living.setVelocity(direction.clone().multiply(0.8).setY(0.3));
            }
        }

        // Effects
        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, checkLoc, 3, 0.3, 0.3, 0.3, 0);
        player.getWorld().spawnParticle(Particle.CRIT, checkLoc, 25, 0.4, 0.4, 0.4, 0.1);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1.3f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.8f, 1.5f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bSonic Strike!"));
    }
}
