package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TimeEcho extends AbstractAbility {

    private static final Map<UUID, Location> savedLocations = new HashMap<>();

    public TimeEcho(OblivionPowers plugin) {
        super(plugin, "time_echo", "Time Echo",
                "Save a position and teleport back later",
                OblivionType.TIME, 1, 40);
    }

    @Override
    public void activate(Player player) {
        UUID uuid = player.getUniqueId();

        if (savedLocations.containsKey(uuid)) {
            // Teleport back
            Location loc = savedLocations.remove(uuid);
            player.teleport(loc);
            player.getWorld().playSound(loc, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
            player.getWorld().spawnParticle(Particle.PORTAL, loc.add(0, 1, 0), 40, 0.5, 0.8, 0.5, 0.1);
            player.sendActionBar(net.kyori.adventure.text.Component.text("§bTeleported back!"));
            startCooldown(player);
        } else {
            // Save position
            Location loc = player.getLocation().clone();
            savedLocations.put(uuid, loc);
            player.getWorld().playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.5f);
            player.getWorld().spawnParticle(Particle.END_ROD, loc.add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.02);

            String coords = String.format("%.0f, %.0f, %.0f", loc.getX(), loc.getY(), loc.getZ());
            player.sendActionBar(net.kyori.adventure.text.Component.text("§bPosition saved: §f" + coords));

            // Shorter cooldown for saving
            plugin.getPlayerDataManager().getPlayerData(player).setCooldown(getId(), 8000); // 8 sec
        }
    }
}
