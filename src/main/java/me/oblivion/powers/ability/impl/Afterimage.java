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

import java.util.ArrayList;
import java.util.List;

public class Afterimage extends AbstractAbility {

    public Afterimage(OblivionPowers plugin) {
        super(plugin, "speed_afterimage", "Afterimage",
                "Create temporary afterimages to confuse opponents",
                OblivionType.SPEED, 2, 45);
    }

    @Override
    public void activate(Player player) {
        List<ArmorStand> images = new ArrayList<>();
        Location origin = player.getLocation();

        for (int i = 0; i < 4; i++) {
            Vector offset = origin.getDirection().clone().multiply(-1.8 * (i + 1));
            Location loc = origin.clone().add(offset).add(0, 0.1, 0);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(true);
                as.setGravity(false);
                as.setBasePlate(false);
                as.setArms(true);
                as.setCustomNameVisible(false);
                as.setSmall(false);
                // Copy player look roughly
                as.setRotation(player.getLocation().getYaw(), 0);
            });
            images.add(stand);
        }

        player.getWorld().playSound(origin, Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1f, 1.2f);

        // Remove afterimages after short time
        new BukkitRunnable() {
            @Override
            public void run() {
                for (ArmorStand stand : images) {
                    if (stand.isValid()) {
                        stand.getWorld().spawnParticle(Particle.CLOUD, stand.getLocation().add(0, 1, 0), 8, 0.2, 0.4, 0.2, 0.02);
                        stand.remove();
                    }
                }
            }
        }.runTaskLater(plugin, 45L); // 2.25 seconds

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bAfterimage!"));
    }
}
