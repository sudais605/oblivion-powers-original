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

    // Stores last position for each player
    private static final Map<UUID, Location> lastPositions = new HashMap<>();

    public TimeEcho(OblivionPowers plugin) {
        super(plugin, "time_echo", "Time Echo",
                "Return to your previously saved position",
                OblivionType.TIME, 1, 55);
    }

    @Override
    public void activate(Player player) {
        UUID uuid = player.getUniqueId();
        Location current = player.getLocation().clone();

        if (!lastPositions.containsKey(uuid)) {
            // First use - save current position
            lastPositions.put(uuid, current);
            player.sendActionBar(net.kyori.adventure.text.Component.text("§bPosition saved! Use again to return."));
            player.getWorld().playSound(current, Sound.BLOCK_BEACON_ACTIVATE, 0.7f, 1.5f);
            startCooldown(player);
            return;
        }

        Location saved = lastPositions.get(uuid);
        lastPositions.put(uuid, current); // Save new position for next time

        // Visual effect
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 40, 0.5, 1, 0.5, 0.1);
        player.teleport(saved);
        player.getWorld().spawnParticle(Particle.PORTAL, saved, 40, 0.5, 1, 0.5, 0.1);
        player.getWorld().playSound(saved, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.8f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bTime Echo!"));
    }
}
