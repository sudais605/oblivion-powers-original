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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class BloodMark extends AbstractAbility {

    public BloodMark(OblivionPowers plugin) {
        super(plugin, "blood_mark", "Blood Mark",
                "Mark an enemy for increased damage",
                OblivionType.BLOOD, 1, 30);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(12);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        if (!canDamage(player, target)) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
            return;
        }

        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20 * 8, 0));
        target.damage(5.0, player);

        Location loc = target.getLocation().add(0, 1, 0);
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT, 0.9f, 0.6f);
        loc.getWorld().spawnParticle(Particle.DUST, loc, 25, 0.4, 0.5, 0.4, 0,
                new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 0, 30), 1.3f));
        loc.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, loc, 5, 0.3, 0.4, 0.3, 0);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§4Blood Mark!"));
    }
}
