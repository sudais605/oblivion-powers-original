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

public class WeaponOverdrive extends AbstractAbility {

    public WeaponOverdrive(OblivionPowers plugin) {
        super(plugin, "strength_weapon_overdrive", "Weapon Overdrive",
                "Temporarily boost attack and damage nearby enemies",
                OblivionType.STRENGTH, 2, 45);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 8, 2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 8, 0));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_IRON_GOLEM_ATTACK, 1f, 0.8f);
        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.1);

        // Small AoE burst
        for (Entity entity : player.getNearbyEntities(3.5, 2.5, 3.5)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(6.0, player);
            }
        }

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 160 || !player.isOnline()) {
                    cancel();
                    return;
                }
                if (ticks % 10 == 0) {
                    player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 5, 0.4, 0.4, 0.4, 0.05);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cWeapon Overdrive!"));
    }
}
