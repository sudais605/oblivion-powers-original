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

public class GravityPull extends AbstractAbility {

    public GravityPull(OblivionPowers plugin) {
        super(plugin, "void_gravity_pull", "Gravity Pull",
                "Pull nearby enemies towards you",
                OblivionType.VOID, 1, 40);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        for (Entity entity : center.getWorld().getNearbyEntities(center, 7, 4, 7)) {
            if (entity instanceof LivingEntity living && entity != player) {
                Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(1.1).setY(0.25);
                living.setVelocity(pull);
                living.damage(3.0, player);
            }
        }

        // Visual
        center.getWorld().spawnParticle(Particle.PORTAL, center.add(0, 1, 0), 60, 1.5, 1, 1.5, 0.1);
        center.getWorld().spawnParticle(Particle.SQUID_INK, center, 20, 1.2, 0.5, 1.2, 0.05);
        center.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.5f);
        center.getWorld().playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 0.8f, 0.7f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Gravity Pull!"));
    }
}
