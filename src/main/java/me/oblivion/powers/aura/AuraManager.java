package me.oblivion.powers.aura;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class AuraManager {

    private final OblivionPowers plugin;
    private int tick = 0;

    public AuraManager(OblivionPowers plugin) {
        this.plugin = plugin;
        start();
    }

    private void start() {
        new BukkitRunnable() {
            @Override
            public void run() {
                tick++;
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    showAura(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 3L); // every 3 ticks
    }

    private void showAura(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null || data.isBroken()) return;

        Location loc = player.getLocation().add(0, 1.0, 0);

        switch (type) {
            case ASTRA -> {
                // Soft purple + end rod
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 1, 0.4, 0.5, 0.4, 0.01);
                if (tick % 2 == 0) {
                    loc.getWorld().spawnParticle(Particle.DUST, loc, 2, 0.35, 0.4, 0.35, 0,
                            new Particle.DustOptions(Color.fromRGB(170, 80, 255), 0.9f));
                }
            }
            case STRENGTH -> {
                // Red sparks
                loc.getWorld().spawnParticle(Particle.CRIT, loc, 2, 0.35, 0.4, 0.35, 0.02);
                if (tick % 3 == 0) {
                    loc.getWorld().spawnParticle(Particle.DUST, loc, 1, 0.3, 0.3, 0.3, 0,
                            new Particle.DustOptions(Color.fromRGB(200, 30, 30), 1.0f));
                }
            }
            case TIME -> {
                // Soft cyan dust
                loc.getWorld().spawnParticle(Particle.DUST, loc, 2, 0.35, 0.45, 0.35, 0,
                        new Particle.DustOptions(Color.fromRGB(80, 200, 255), 0.9f));
            }
            case SPEED -> {
                // White cloud trails
                loc.getWorld().spawnParticle(Particle.CLOUD, loc, 1, 0.25, 0.2, 0.25, 0.01);
            }
            case LIGHTNING -> {
                // Electric sparks
                if (tick % 2 == 0) {
                    loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc, 2, 0.4, 0.5, 0.4, 0.02);
                }
            }
            case VOID -> {
                // Dark purple portal
                loc.getWorld().spawnParticle(Particle.PORTAL, loc, 3, 0.3, 0.4, 0.3, 0.01);
            }
            case FROST -> {
                // Snowflakes
                loc.getWorld().spawnParticle(Particle.SNOWFLAKE, loc, 2, 0.35, 0.4, 0.35, 0.01);
            }
            case NATURE -> {
                // Happy villager + green
                loc.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 1, 0.35, 0.4, 0.35, 0);
                if (tick % 3 == 0) {
                    loc.getWorld().spawnParticle(Particle.DUST, loc, 1, 0.3, 0.3, 0.3, 0,
                            new Particle.DustOptions(Color.fromRGB(50, 180, 50), 0.9f));
                }
            }
            case BLOOD -> {
                // Red dust
                loc.getWorld().spawnParticle(Particle.DUST, loc, 2, 0.3, 0.4, 0.3, 0,
                        new Particle.DustOptions(Color.fromRGB(160, 10, 30), 1.0f));
            }
            case UNIVERSE -> {
                // End rod + purple
                loc.getWorld().spawnParticle(Particle.END_ROD, loc, 1, 0.35, 0.45, 0.35, 0.01);
                if (tick % 2 == 0) {
                    loc.getWorld().spawnParticle(Particle.DUST, loc, 1, 0.3, 0.3, 0.3, 0,
                            new Particle.DustOptions(Color.fromRGB(120, 40, 200), 1.0f));
                }
            }
        }
    }
}
