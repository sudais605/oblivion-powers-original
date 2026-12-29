package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class BloodDrain extends AbstractAbility {

    public BloodDrain(OblivionPowers plugin) {
        super(plugin, "blood_drain", "Blood Drain",
                "Drain health from an enemy",
                OblivionType.BLOOD, 2, 40);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(10);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        if (!canDamage(player, target)) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
            return;
        }

        double damage = 8.0;
        target.damage(damage, player);

        double max = player.getAttribute(Attribute.MAX_HEALTH).getValue();
        player.setHealth(Math.min(max, player.getHealth() + damage * 0.6));

        Location loc = target.getLocation().add(0, 1, 0);
        loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_HURT, 0.8f, 0.9f);
        loc.getWorld().spawnParticle(Particle.DUST, loc, 20, 0.4, 0.5, 0.4, 0,
                new Particle.DustOptions(org.bukkit.Color.fromRGB(160, 0, 20), 1.2f));
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 5, 0.3, 0.3, 0.3, 0);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§4Blood Drain!"));
    }
}
