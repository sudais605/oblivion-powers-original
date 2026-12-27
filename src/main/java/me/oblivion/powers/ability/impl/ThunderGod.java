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

public class ThunderGod extends AbstractAbility {

    public ThunderGod(OblivionPowers plugin) {
        super(plugin, "lightning_thunder_god", "Thunder God",
                "Call multiple powerful lightning strikes around you",
                OblivionType.LIGHTNING, 4, 95);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.3f, 0.8f);

        new BukkitRunnable() {
            int strikes = 0;

            @Override
            public void run() {
                if (strikes++ >= 6) {
                    cancel();
                    return;
                }

                double angle = Math.random() * Math.PI * 2;
                double dist = 2 + Math.random() * 5;
                Location strikeLoc = center.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
                strikeLoc.setY(center.getWorld().getHighestBlockYAt(strikeLoc) + 1);

                strikeLoc.getWorld().strikeLightningEffect(strikeLoc);
                strikeLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, strikeLoc, 40, 0.6, 1.5, 0.6, 0.15);
                strikeLoc.getWorld().playSound(strikeLoc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1f, 1.1f);

                for (Entity entity : strikeLoc.getWorld().getNearbyEntities(strikeLoc, 2.5, 3, 2.5)) {
                    if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                        living.damage(11.0, player);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 6L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§e§lTHUNDER GOD!"));
    }
}
