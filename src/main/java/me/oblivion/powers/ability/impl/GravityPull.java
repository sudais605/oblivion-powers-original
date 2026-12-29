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
                OblivionType.VOID, 1, 30);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 0.9f, 0.5f);
        player.getWorld().spawnParticle(Particle.PORTAL, center.add(0, 1, 0), 40, 1.5, 1, 1.5, 0.1);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 8, 4, 8)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                Vector pull = player.getLocation().toVector().subtract(living.getLocation().toVector()).normalize().multiply(1.4);
                living.setVelocity(pull.setY(0.35));
                living.damage(4.0, player);
            }
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Gravity Pull!"));
    }
}
