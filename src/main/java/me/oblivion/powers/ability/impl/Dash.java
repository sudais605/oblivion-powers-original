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
        super(plugin, "speed_dash", "Dash", "Dash up to 10 blocks in the direction you are looking",
                OblivionType.SPEED, 1, 20);
    }

    @Override
    public void activate(Player player) {
        Location loc = player.getLocation();
        Vector direction = loc.getDirection().normalize().multiply(1.8);

        player.setVelocity(direction);
        player.getWorld().playSound(loc, Sound.ENTITY_ENDER_DRAGON_FLAP, 0.7f, 1.6f);
        player.getWorld().spawnParticle(Particle.CLOUD, loc, 25, 0.4, 0.3, 0.4, 0.05);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bDash!"));
    }
}
