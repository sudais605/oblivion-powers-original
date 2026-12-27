package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Afterimage extends AbstractAbility {

    public Afterimage(OblivionPowers plugin) {
        super(plugin, "speed_afterimage", "Afterimage",
                "Leave behind temporary afterimages",
                OblivionType.SPEED, 2, 35);
    }

    @Override
    public void activate(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.7f, 1.6f);

        for (int i = 0; i < 3; i++) {
            Location loc = player.getLocation().clone().add(
                    (Math.random() - 0.5) * 2.5,
                    0,
                    (Math.random() - 0.5) * 2.5
            );

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.setCustomNameVisible(false);
            });

            // Visual only
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks++ > 40 || !stand.isValid()) {
                        if (stand.isValid()) stand.remove();
                        cancel();
                        return;
                    }
                    stand.getWorld().spawnParticle(Particle.CLOUD, stand.getLocation().add(0, 1, 0), 3, 0.2, 0.3, 0.2, 0.01);
                }
            }.runTaskTimer(plugin, 0L, 2L);
        }

        // Small dash
        Vector dir = player.getLocation().getDirection().normalize().multiply(1.3);
        player.setVelocity(dir.setY(0.15));

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bAfterimage!"));
    }
}
