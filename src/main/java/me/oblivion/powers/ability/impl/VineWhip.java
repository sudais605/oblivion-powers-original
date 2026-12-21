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
import org.bukkit.util.Vector;

public class VineWhip extends AbstractAbility {

    public VineWhip(OblivionPowers plugin) {
        super(plugin, "nature_vine_whip", "Vine Whip",
                "Magical vines attack enemies and apply knockback",
                OblivionType.NATURE, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        // Whip effect in front
        for (int i = 1; i <= 6; i++) {
            Location point = eye.clone().add(direction.clone().multiply(i * 1.1));
            point.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, point, 3, 0.15, 0.15, 0.15, 0);
            point.getWorld().spawnParticle(Particle.ITEM, point, 2, 0.1, 0.1, 0.1, 0.01,
                    new org.bukkit.inventory.ItemStack(org.bukkit.Material.VINE));
        }

        Location checkLoc = player.getLocation().add(direction.multiply(4));
        for (Entity entity : player.getWorld().getNearbyEntities(checkLoc, 3.5, 2.5, 3.5)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(8.0, player);
                Vector knock = direction.clone().multiply(1.3).setY(0.35);
                living.setVelocity(knock);
            }
        }

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.7f);
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_VINE_STEP, 1f, 0.8f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§aVine Whip!"));
    }
}
