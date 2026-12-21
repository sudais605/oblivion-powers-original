package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class BloodMark extends AbstractAbility {

    public BloodMark(OblivionPowers plugin) {
        super(plugin, "blood_mark", "Blood Mark",
                "Mark a target and provide a temporary tracking effect",
                OblivionType.BLOOD, 1, 40);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(15);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20 * 12, 0));
        target.damage(3.0, player);

        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.4f, 1.8f);
        target.getWorld().spawnParticle(Particle.DUST, target.getLocation().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0,
                new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 0, 0), 1.3f));

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cBlood Mark applied!"));
    }
}
