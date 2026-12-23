package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class Dash extends AbstractAbility {

    public Dash(OblivionPowers plugin) {
        super(plugin, "speed_dash", "Dash", "Dash forward quickly",
                OblivionType.SPEED, 1, 20);
    }

    @Override
    public void activate(Player player) {
        Location loc = player.getLocation();
        Vector direction = loc.getDirection().normalize().multiply(2.4); // pehle 1.8 tha, ab tez
        direction.setY(Math.max(0.18, direction.getY()));

        player.setVelocity(direction);
        player.getWorld().playSound(loc, Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8f, 1.7f);
        player.getWorld().spawnParticle(Particle.CLOUD, loc, 30, 0.5, 0.3, 0.5, 0.06);
        player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc.add(0, 1, 0), 2);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bDash!"));
    }
}
