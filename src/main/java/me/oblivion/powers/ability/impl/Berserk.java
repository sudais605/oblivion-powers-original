package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class Berserk extends AbstractAbility {

    public Berserk(OblivionPowers plugin) {
        super(plugin, "strength_berserk", "Berserk",
                "Temporarily increase attack power and knockback resistance with a powerful shockwave",
                OblivionType.STRENGTH, 3, 75);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        // Temporary rising blocks visual (safe - no permanent change)
        List<Location> raisedBlocks = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (x == 0 && z == 0) continue;
                Block block = center.clone().add(x, -1, z).getBlock();
                if (block.getType().isSolid()) {
                    raisedBlocks.add(block.getLocation());
                }
            }
        }

        // Shockwave effect
        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.7f);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center, 3);
        player.getWorld().spawnParticle(Particle.BLOCK, center, 40, 1.5, 0.3, 1.5, 0.1, Material.DIRT.createBlockData());

        // Damage + knockback nearby enemies
        for (Entity entity : center.getWorld().getNearbyEntities(center, 5, 3, 5)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(8.0, player);
                Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.4).setY(0.45);
                living.setVelocity(knock);
            }
        }

        // Strength effect
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                org.bukkit.potion.PotionEffectType.STRENGTH, 20 * 8, 1));
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                org.bukkit.potion.PotionEffectType.RESISTANCE, 20 * 8, 0));

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§4Berserk!"));
    }
}
