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

public class TimeFreeze extends AbstractAbility {

    public TimeFreeze(OblivionPowers plugin) {
        super(plugin, "time_freeze", "Time Freeze",
                "After 5 successful hits, freeze the target for 2 seconds",
                OblivionType.TIME, 2, 60);
    }

    @Override
    public void activate(Player player) {
        // Simplified version - freezes nearest enemy in front
        Entity target = player.getTargetEntity(8);

        if (target instanceof LivingEntity living && target != player) {
            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 10)); // almost frozen
            living.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 40, 128)); // prevent jump

            living.getWorld().spawnParticle(Particle.SNOWFLAKE, living.getLocation().add(0, 1, 0), 30, 0.4, 0.6, 0.4, 0.02);
            living.getWorld().playSound(living.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 0.5f);

            startCooldown(player);
            player.sendActionBar(net.kyori.adventure.text.Component.text("§bTarget Frozen!"));
        } else {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
        }
    }
}
