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
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class VineWhip extends AbstractAbility {

    public VineWhip(OblivionPowers plugin) {
        super(plugin, "nature_vine_whip", "Vine Whip",
                "Vines attack and apply lingering damage",
                OblivionType.NATURE, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        for (int i = 1; i <= 7; i++) {
            Location point = eye.clone().add(direction.clone().multiply(i * 1.15));
            point.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, point, 3, 0.15, 0.15, 0.15, 0);
            point.getWorld().spawnParticle(Particle.ITEM, point, 2, 0.1, 0.1, 0.1, 0.01, new ItemStack(Material.VINE));
        }

        Location checkLoc = player.getLocation().add(direction.multiply(4.5));
        for (Entity entity : player.getWorld().getNearbyEntities(checkLoc, 3.8, 2.5, 3.8)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(7.0, player);
                Vector knock = direction.clone().multiply(1.2).setY(0.35);
                living.setVelocity(knock);

                // 5 second DoT
                new BukkitRunnable() {
                    int ticks = 0;
                    @Override
                    public void run() {
                        if (ticks++ >= 5 || !living.isValid() || living.isDead()) {
                            cancel();
                            return;
                        }
                        if (canDamage(player, living)) {
                            living.damage(1.8, player);
                        }
                        living.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, living.getLocation().add(0, 1, 0), 4, 0.3, 0.4, 0.3, 0);
                    }
                }.runTaskTimer(plugin, 20L, 20L);
            }
        }

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.7f);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_VINE_STEP, 1f, 0.8f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§aVine Whip!"));
    }
}
