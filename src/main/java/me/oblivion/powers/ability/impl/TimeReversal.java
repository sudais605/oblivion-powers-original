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
                "Recover a portion of recently lost health",
                OblivionType.TIME, 3, 75);
    }

    @Override
    public void activate(Player player) {
        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double current = player.getHealth();
        double healAmount = maxHealth * 0.35; // 35% of max health

        double newHealth = Math.min(maxHealth, current + healAmount);
        player.setHealth(newHealth);

        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.2, 0), 12, 0.4, 0.5, 0.4, 0.1);
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.02);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.7f, 1.4f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bTime Reversal! Health restored."));
    }
}
