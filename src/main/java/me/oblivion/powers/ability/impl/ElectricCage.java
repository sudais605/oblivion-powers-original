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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class ElectricCage extends AbstractAbility {

    public ElectricCage(OblivionPowers plugin) {
        super(plugin, "lightning_electric_cage", "Electric Cage",
                "Create an electric cage around the target and temporarily trap them",
                OblivionType.LIGHTNING, 3, 65);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(10);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        Location center = target.getLocation();

        // Trap effect
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 4, 6));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 20 * 4, 128));
        target.damage(5.0, player);

        player.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.6f);

        // Cage visual for 4 seconds
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 80 || !target.isValid()) {
                    cancel();
                    return;
                }

                Location loc = target.getLocation().add(0, 1, 0);

                // Circle particles
                for (int i = 0; i < 12; i++) {
                    double angle = (i * 30) * Math.PI / 180;
                    double x = Math.cos(angle) * 1.3;
                    double z = Math.sin(angle) * 1.3;
                    loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK,
                            loc.clone().add(x, 0, z), 1, 0, 0, 0, 0);
                    loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK,
                            loc.clone().add(x, 1.2, z), 1, 0, 0, 0, 0);
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§eElectric Cage!"));
    }
}
