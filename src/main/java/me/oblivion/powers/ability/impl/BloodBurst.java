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
                "Create a blood-energy explosion damaging nearby enemies",
                OblivionType.BLOOD, 3, 70);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 0.7f);
        center.getWorld().spawnParticle(Particle.DUST, center.clone().add(0, 1, 0), 50, 1.5, 1, 1.5, 0,
                new Particle.DustOptions(org.bukkit.Color.fromRGB(160, 0, 0), 1.5f));
        center.getWorld().spawnParticle(Particle.EXPLOSION, center, 2);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 5.5, 3.5, 5.5)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(10.0, player);
                Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.1).setY(0.4);
                living.setVelocity(knock);
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cBlood Burst!"));
    }
}
