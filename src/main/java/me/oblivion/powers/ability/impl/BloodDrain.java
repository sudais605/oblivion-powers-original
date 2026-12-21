package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class BloodDrain extends AbstractAbility {

    public BloodDrain(OblivionPowers plugin) {
        super(plugin, "blood_drain", "Blood Drain",
                "Damage an enemy and recover a limited amount of health",
                OblivionType.BLOOD, 2, 55);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(8);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        target.damage(8.0, player);

        double max = player.getAttribute(Attribute.MAX_HEALTH).getValue();
        double newHealth = Math.min(max, player.getHealth() + 5.0);
        player.setHealth(newHealth);

        target.getWorld().spawnParticle(Particle.DUST, target.getLocation().add(0, 1, 0), 25, 0.4, 0.5, 0.4, 0,
                new Particle.DustOptions(org.bukkit.Color.RED, 1.2f));
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.3, 0), 5, 0.3, 0.3, 0.3, 0);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1f, 0.6f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cBlood Drain!"));
    }
}
