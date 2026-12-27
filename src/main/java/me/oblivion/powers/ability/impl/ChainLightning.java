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

import java.util.ArrayList;
import java.util.List;

public class ChainLightning extends AbstractAbility {

    public ChainLightning(OblivionPowers plugin) {
        super(plugin, "lightning_chain_lightning", "Chain Lightning",
                "Lightning jumps between enemies",
                OblivionType.LIGHTNING, 2, 50);
    }

    @Override
    public void activate(Player player) {
        Entity firstTarget = player.getTargetEntity(12);

        if (!(firstTarget instanceof LivingEntity start) || firstTarget == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        if (!canDamage(player, start)) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
            return;
        }

        List<LivingEntity> hit = new ArrayList<>();
        hit.add(start);

        start.damage(11.0, player);
        playEffect(start.getLocation());

        new BukkitRunnable() {
            int jumps = 0;
            LivingEntity current = start;

            @Override
            public void run() {
                if (jumps >= 4) {
                    cancel();
                    return;
                }

                LivingEntity next = null;
                double closest = 8.0;

                for (Entity entity : current.getWorld().getNearbyEntities(current.getLocation(), 8, 4, 8)) {
                    if (entity instanceof LivingEntity living && entity != player && !hit.contains(living) && canDamage(player, living)) {
                        double dist = living.getLocation().distance(current.getLocation());
                        if (dist < closest) {
                            closest = dist;
                            next = living;
                        }
                    }
                }

                if (next == null) {
                    cancel();
                    return;
                }

                drawLine(current.getLocation().add(0, 1, 0), next.getLocation().add(0, 1, 0));
                next.damage(9.0 - jumps, player);
                playEffect(next.getLocation());
                hit.add(next);
                current = next;
                jumps++;
            }
        }.runTaskTimer(plugin, 3L, 4L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§eChain Lightning!"));
    }

    private void playEffect(Location loc) {
        loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc.clone().add(0, 1, 0), 30, 0.4, 0.6, 0.4, 0.1);
        loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.8f, 1.5f);
    }

    private void drawLine(Location from, Location to) {
        double distance = from.distance(to);
        int points = (int) (distance * 5);
        for (int i = 0; i <= points; i++) {
            double ratio = (double) i / points;
            Location point = from.clone().add(to.clone().subtract(from).multiply(ratio));
            point.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, point, 1, 0, 0, 0, 0);
        }
    }
}
