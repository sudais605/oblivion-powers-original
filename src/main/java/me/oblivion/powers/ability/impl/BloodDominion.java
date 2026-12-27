package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class BloodDominion extends AbstractAbility {

    public BloodDominion(OblivionPowers plugin) {
        super(plugin, "blood_dominion", "Blood Dominion",
                "Drain life from nearby enemies and heal yourself",
                OblivionType.BLOOD, 4, 95);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_WITHER_HURT, 0.9f, 0.7f);
        player.getWorld().playSound(center, Sound.ENTITY_PLAYER_HURT, 0.8f, 0.5f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 10; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double radius = Math.random() * 5.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, 0.5 + Math.random(), Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.DUST, p, 2, 0.1, 0.1, 0.1, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 0, 30), 1.3f));
                }

                if (ticks % 8 == 0) {
                    double totalHealed = 0;
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 5.5, 3.5, 5.5)) {
                        if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                            living.damage(4.0, player);
                            totalHealed += 2.0;
                            living.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, living.getLocation().add(0, 1, 0), 3, 0.2, 0.3, 0.2, 0);
                        }
                    }
                    if (totalHealed > 0) {
                        double max = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                        player.setHealth(Math.min(max, player.getHealth() + totalHealed));
                        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 3, 0.3, 0.3, 0.3, 0);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§4§lBLOOD DOMINION!"));
    }
}
