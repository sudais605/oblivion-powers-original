package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class TitanSmash extends AbstractAbility {

    public TitanSmash(OblivionPowers plugin) {
        super(plugin, "strength_titan_smash", "Titan Smash",
                "A powerful ground impact with massive damage and knockback",
                OblivionType.STRENGTH, 4, 85);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.4f, 0.5f);
        player.getWorld().playSound(center, Sound.ENTITY_IRON_GOLEM_ATTACK, 1f, 0.6f);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center, 4);
        player.getWorld().spawnParticle(Particle.BLOCK, center, 60, 2.5, 0.4, 2.5, 0.1, Material.DIRT.createBlockData());
        player.getWorld().spawnParticle(Particle.CRIT, center, 40, 2, 0.5, 2, 0.15);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 7, 4, 7)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(16.0, player);
                Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.8).setY(0.7);
                living.setVelocity(knock);
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§c§lTITAN SMASH!"));
    }
}
