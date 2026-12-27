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
                "Fast powerful strike",
                OblivionType.SPEED, 3, 50);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        player.setVelocity(direction.clone().multiply(1.35).setY(0.18));

        Location checkLoc = player.getLocation().add(direction.multiply(3.8));
        for (Entity entity : player.getWorld().getNearbyEntities(checkLoc, 3.2, 2.2, 3.2)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(12.0, player);
                living.setVelocity(direction.clone().multiply(1.1).setY(0.35));
            }
        }

        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, checkLoc, 4, 0.4, 0.3, 0.4, 0);
        player.getWorld().spawnParticle(Particle.CRIT, checkLoc, 35, 0.5, 0.4, 0.5, 0.12);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1.4f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.9f, 1.6f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bSonic Strike!"));
    }
}
