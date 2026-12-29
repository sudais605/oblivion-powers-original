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

public class VoidCollapse extends AbstractAbility {

    public VoidCollapse(OblivionPowers plugin) {
        super(plugin, "void_collapse", "Void Collapse",
                "Collapse void energy for high damage",
                OblivionType.VOID, 3, 55);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.1f, 0.5f);
        player.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_SCREAM, 0.6f, 0.7f);
        player.getWorld().spawnParticle(Particle.PORTAL, center, 60, 2, 1.5, 2, 0.15);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center, 3);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 4, 6)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(11.0, player);
                Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.3).setY(0.45);
                living.setVelocity(knock);
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Void Collapse!"));
    }
}
