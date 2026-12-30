package me.oblivion.powers.ceremony;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CeremonyManager {

    private final OblivionPowers plugin;
    private final Set<UUID> inCeremony = new HashSet<>();

    public CeremonyManager(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    public boolean isInCeremony(Player player) {
        return inCeremony.contains(player.getUniqueId());
    }

    public void startCeremony(Player player) {
        if (inCeremony.contains(player.getUniqueId())) {
            player.sendMessage("§cAlready in ceremony!");
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.getOblivionType() != null) {
            player.sendMessage("§cYou already have an Oblivion!");
            return;
        }

        inCeremony.add(player.getUniqueId());

        Location start = player.getLocation().clone();
        Location air = start.clone().add(0, 4.0, 0);

        // Lift player
        player.teleport(air);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setVelocity(new Vector(0, 0.1, 0));

        // Message
        player.sendTitle("§d§lOBLIVION", "§7The powers awaken...", 10, 40, 10);
        player.getWorld().playSound(air, Sound.BLOCK_BEACON_ACTIVATE, 1.2f, 0.7f);
        player.getWorld().playSound(air, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.6f, 1.4f);

        // Spawn 10 orbiting Oblivions
        List<ArmorStand> stands = new ArrayList<>();
        OblivionType[] types = OblivionType.values();

        for (int i = 0; i < types.length; i++) {
            final OblivionType type = types[i];
            double angle = Math.toRadians(i * 36);
            Location loc = air.clone().add(Math.cos(angle) * 3.2, 0.3, Math.sin(angle) * 3.2);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.setInvulnerable(true);
                as.getEquipment().setHelmet(new ItemStack(type.getDefaultMaterial()));
                as.setCustomNameVisible(true);
                as.customName(net.kyori.adventure.text.Component.text(type.getDisplayName())
                        .color(net.kyori.adventure.text.format.NamedTextColor.LIGHT_PURPLE));
            });
            stands.add(stand);
        }

        // Main cinematic task
        new BukkitRunnable() {
            double rotation = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks++ > 160) { // ~8 seconds
                    // === END CEREMONY ===
                    for (ArmorStand s : stands) {
                        if (s.isValid()) s.remove();
                    }

                    // Select random Oblivion
                    OblivionType selected = types[ThreadLocalRandom.current().nextInt(types.length)];

                    // Give Oblivion
                    ItemManager.giveOblivion(player, selected);
                    data.setOblivionType(selected);
                    data.setUpgradeLevel(0);
                    data.setDeaths(0);
                    data.setCondition(100);
                    plugin.getPlayerDataManager().savePlayerData(player);

                    // Final effects
                    Location finalLoc = player.getLocation();
                    player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, finalLoc, 80, 1, 1.5, 1, 0.15);
                    player.getWorld().spawnParticle(Particle.END_ROD, finalLoc, 50, 0.8, 1.2, 0.8, 0.08);
                    player.getWorld().playSound(finalLoc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.2f, 1.0f);
                    player.getWorld().playSound(finalLoc, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);

                    player.sendTitle("§d§l" + selected.getDisplayName(), "§fYou have been chosen", 10, 60, 20);
                    player.sendMessage("§d§l✦ You received the §f" + selected.getDisplayName() + " Oblivion§d!");

                    // Let player fall back
                    player.setFlying(false);
                    player.setAllowFlight(false);
                    player.setVelocity(new Vector(0, -0.4, 0));

                    inCeremony.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                // Keep player in air
                if (player.getLocation().getY() < air.getY() - 0.5) {
                    player.teleport(air);
                }
                player.setFlying(true);

                // Rotate Oblivions
                rotation += 0.11;
                Location center = player.getLocation().add(0, 0.8, 0);

                for (int i = 0; i < stands.size(); i++) {
                    ArmorStand stand = stands.get(i);
                    if (!stand.isValid()) continue;
                    double angle = rotation + Math.toRadians(i * 36);
                    Location newLoc = center.clone().add(Math.cos(angle) * 3.2, Math.sin(ticks * 0.08) * 0.25, Math.sin(angle) * 3.2);
                    stand.teleport(newLoc);
                }

                // === PARTICLES (video style) ===
                // Falling green/cyan particles
                for (int i = 0; i < 12; i++) {
                    double ox = (Math.random() - 0.5) * 8;
                    double oz = (Math.random() - 0.5) * 8;
                    Location p = center.clone().add(ox, 4 + Math.random() * 3, oz);
                    p.getWorld().spawnParticle(Particle.END_ROD, p, 1, 0, 0, 0, 0);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(Color.fromRGB(80, 255, 200), 1.2f));
                }

                // Circle rings
                if (ticks % 3 == 0) {
                    for (int i = 0; i < 20; i++) {
                        double angle = (ticks * 0.2) + (i * Math.PI / 10);
                        Location p = center.clone().add(Math.cos(angle) * 4.5, 0.2, Math.sin(angle) * 4.5);
                        p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                                new Particle.DustOptions(Color.fromRGB(180, 100, 255), 1.1f));
                    }
                }

                // Center beam
                if (ticks % 2 == 0) {
                    for (int y = 0; y < 6; y++) {
                        Location beam = center.clone().add(0, y * 0.6, 0);
                        beam.getWorld().spawnParticle(Particle.END_ROD, beam, 2, 0.1, 0, 0.1, 0.01);
                    }
                }

                // Ambient sound
                if (ticks % 20 == 0) {
                    player.getWorld().playSound(center, Sound.BLOCK_BEACON_AMBIENT, 0.7f, 1.1f);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
