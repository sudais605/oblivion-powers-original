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

public class Berserk extends AbstractAbility {

    public Berserk(OblivionPowers plugin) {
        super(plugin, "strength_berserk", "Berserk",
                "Enter a rage state with high damage and resistance",
                OblivionType.STRENGTH, 3, 70);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 12, 2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 20 * 12, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 12, 1));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1f, 0.9f);
        player.getWorld().spawnParticle(Particle.ANGRY_VILLAGER, player.getLocation().add(0, 1.5, 0), 15, 0.5, 0.5, 0.5, 0);

        // Initial burst
        for (Entity entity : player.getNearbyEntities(4.0, 3.0, 4.0)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(8.0, player);
            }
        }

        new BukkitRunnable() {
            int timeLeft = 12;
            @Override
            public void run() {
                if (timeLeft <= 0 || !player.isOnline()) {
                    player.sendActionBar(net.kyori.adventure.text.Component.text("§7Berserk ended"));
                    cancel();
                    return;
                }
                player.sendActionBar(net.kyori.adventure.text.Component.text("§cBerserk §e" + timeLeft + "s"));
                player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 4, 0.4, 0.4, 0.4, 0.05);
                timeLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        startCooldown(player);
    }
}
