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

public class BloodBurst extends AbstractAbility {

    public BloodBurst(OblivionPowers plugin) {
        super(plugin, "blood_burst", "Blood Burst",
                "Explode with blood energy",
                OblivionType.BLOOD, 3, 50);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.7f);
        player.getWorld().playSound(center, Sound.ENTITY_PLAYER_HURT, 0.8f, 0.5f);
        player.getWorld().spawnParticle(Particle.DUST, center, 50, 2, 1, 2, 0,
                new Particle.DustOptions(org.bukkit.Color.fromRGB(160, 0, 20), 1.5f));
        player.getWorld().spawnParticle(Particle.EXPLOSION, center, 2);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 5.5, 3.5, 5.5)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(10.0, player);
                Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.3).setY(0.4);
                living.setVelocity(knock);
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§4Blood Burst!"));
    }
}
