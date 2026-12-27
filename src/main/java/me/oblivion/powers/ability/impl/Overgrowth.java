package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class Overgrowth extends AbstractAbility {

    public Overgrowth(OblivionPowers plugin) {
        super(plugin, "nature_overgrowth", "Overgrowth",
                "A massive growth of vines that traps and damages enemies",
                OblivionType.NATURE, 4, 90);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.BLOCK_GRASS_BREAK, 1.2f, 0.6f);
        player.getWorld().playSound(center, Sound.BLOCK_ROOTS_BREAK, 1f, 0.7f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 100) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 12; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = Math.random() * 6.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, p, 2, 0.2, 0.3, 0.2, 0);
                    p.getWorld().spawnParticle(Particle.ITEM, p, 1, 0.1, 0.1, 0.1, 0.01, new ItemStack(Material.VINE));
                }

                if (ticks % 10 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6.5, 3.5, 6.5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 3));
                            living.damage(3.0, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§a§lOVERGROWTH!"));
    }
}
