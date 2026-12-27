package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class TimeReversal extends AbstractAbility {

    public TimeReversal(OblivionPowers plugin) {
        super(plugin, "time_reversal", "Time Reversal",
                "Restore a portion of your health",
                OblivionType.TIME, 3, 60);
    }

    @Override
    public void activate(Player player) {
        double max = player.getAttribute(Attribute.MAX_HEALTH).getValue();
        double heal = max * 0.35; // 35% heal
        player.setHealth(Math.min(max, player.getHealth() + heal));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.4f);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 12, 0.4, 0.5, 0.4, 0);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.02);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bTime Reversal!"));
    }
}
