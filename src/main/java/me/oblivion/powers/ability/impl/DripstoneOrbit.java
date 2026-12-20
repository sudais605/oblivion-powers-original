package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class DripstoneOrbit extends AbstractAbility {

    public DripstoneOrbit(OblivionPowers plugin) {
        super(plugin, "astra_dripstone_orbit", "Dripstone Orbit",
                "Five dripstones orbit around your head. Left-click when aligned to shoot.",
                OblivionType.ASTRA, 2, 45);
    }

    @Override
    public void activate(Player player) {
        List<ArmorStand> dripstones = new ArrayList<>();
        Location center = player.getLocation().add(0, 1.8, 0);

        for (int i = 0; i < 5; i++) {
            double angle = (i * 72) * Math.PI / 180;
            Location loc = center.clone().add(Math.cos(angle) * 1.4, 0, Math.sin(angle) * 1.4);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.getEquipment().setHelmet(new ItemStack(Material.POINTED_DRIPSTONE));
            });
            dripstones.add(stand);
        }

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_DRIPSTONE_BLOCK_PLACE, 1f, 0.8f);

        new BukkitRunnable() {
            double rotation = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 200 || !player.isOnline()) { // 10 seconds
                    dripstones.forEach(ArmorStand::remove);
                    cancel();
                    return;
                }

                rotation += 0.15;
                Location playerLoc = player.getLocation().add(0, 1.8, 0);

                for (int i = 0; i < dripstones.size(); i++) {
                    double angle = rotation + (i * 72 * Math.PI / 180);
                    Location newLoc = playerLoc.clone().add(Math.cos(angle) * 1.4, 0, Math.sin(angle) * 1.4);
                    dripstones.get(i).teleport(newLoc);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dDripstone Orbit active!"));
    }
}
