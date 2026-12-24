package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Supernova extends AbstractAbility {

    public Supernova(OblivionPowers plugin) {
        super(plugin, "astra_supernova", "Supernova",
                "A large cosmic explosion damaging nearby enemies",
                OblivionType.ASTRA, 4, 90);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();

        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.6f);
        player.getWorld().playSound(center, Sound.ENTITY_WITHER_DEATH, 0.5f, 1.5f);

        // Expanding explosion
        new BukkitRunnable() {
            int radius = 1;

            @Override
            public void run() {
                if (radius > 8) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 30; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;
                    Location p = center.clone().add(x, 0.5 + Math.random(), z);
                    p.getWorld().spawnParticle(Particle.DUST, p, 2, 0.1, 0.1, 0.1, 0,
                            new Particle.DustOptions(Color.fromRGB(180, 50, 255), 1.4f));
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                }

                if (radius % 2 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, radius, 3, radius)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.damage(4.0 + radius * 0.6, player);
                            Vector knock = living.getLocation().toVector().subtract(center.toVector()).normalize().multiply(0.9).setY(0.35);
                            living.setVelocity(knock);
                        }
                    }
                }

                radius++;
            }
        }.runTaskTimer(plugin, 0L, 2L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§d§lSUPERNOVA!"));
    }
}
