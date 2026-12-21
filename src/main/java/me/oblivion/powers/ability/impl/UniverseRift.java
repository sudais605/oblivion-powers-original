package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class UniverseRift extends AbstractAbility {

    public UniverseRift(OblivionPowers plugin) {
        super(plugin, "universe_rift", "Universe Rift",
                "Create a temporary cosmic rift pulling nearby enemies towards it",
                OblivionType.UNIVERSE, 3, 80);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getTargetBlockExact(14) != null
                ? player.getTargetBlockExact(14).getLocation().add(0.5, 1.2, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(9)).add(0, 1, 0);

        player.getWorld().playSound(center, Sound.BLOCK_END_PORTAL_SPAWN, 0.7f, 1.3f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 70) {
                    center.getWorld().spawnParticle(Particle.EXPLOSION, center, 2);
                    cancel();
                    return;
                }

                center.getWorld().spawnParticle(Particle.DUST, center, 12, 0.7, 0.7, 0.7, 0,
                        new Particle.DustOptions(Color.fromRGB(100, 20, 200), 1.3f));
                center.getWorld().spawnParticle(Particle.PORTAL, center, 15, 0.8, 0.8, 0.8, 0.05);
                center.getWorld().spawnParticle(Particle.END_ROD, center, 3, 0.5, 0.5, 0.5, 0.01);

                for (Entity entity : center.getWorld().getNearbyEntities(center, 6.5, 4, 6.5)) {
                    if (entity instanceof LivingEntity living && entity != player) {
                        Vector pull = center.toVector().subtract(living.getLocation().toVector()).normalize().multiply(0.32);
                        living.setVelocity(living.getVelocity().add(pull));
                        if (ticks % 12 == 0) living.damage(2.5, player);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dUniverse Rift!"));
    }
}
