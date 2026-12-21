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
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class VoidCollapse extends AbstractAbility {

    public VoidCollapse(OblivionPowers plugin) {
        super(plugin, "void_void_collapse", "Void Collapse",
                "Create a gravity explosion in the selected area with strong knockback",
                OblivionType.VOID, 3, 75);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(18) != null
                ? player.getTargetBlockExact(18).getLocation().add(0.5, 1, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(10)).add(0, 1, 0);

        // Charging effect
        player.getWorld().playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 1f, 0.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 15) {
                    // Explosion
                    center.getWorld().spawnParticle(Particle.EXPLOSION, center, 3);
                    center.getWorld().spawnParticle(Particle.SQUID_INK, center, 50, 1.5, 1, 1.5, 0.08);
                    center.getWorld().spawnParticle(Particle.PORTAL, center, 40, 1.2, 1, 1.2, 0.1);
                    center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.1f, 0.6f);
                    center.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.4f);

                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 4, 6)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.damage(11.0, player);
                            Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.6).setY(0.55);
                            living.setVelocity(knock);
                        }
                    }
                    cancel();
                    return;
                }

                // Pull-in particles while charging
                center.getWorld().spawnParticle(Particle.PORTAL, center, 15, 1.8, 1, 1.8, 0.05);
                center.getWorld().spawnParticle(Particle.SQUID_INK, center, 8, 1.2, 0.6, 1.2, 0.02);
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§5Void Collapse!"));
    }
}
