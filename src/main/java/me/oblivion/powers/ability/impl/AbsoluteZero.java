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

public class AbsoluteZero extends AbstractAbility {

    public AbsoluteZero(OblivionPowers plugin) {
        super(plugin, "frost_absolute_zero", "Absolute Zero",
                "Freeze everything in a large area for a short time",
                OblivionType.FROST, 4, 100);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.5f);
        player.getWorld().playSound(center, Sound.ENTITY_PLAYER_HURT_FREEZE, 1f, 0.7f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 80) {
                    cancel();
                    return;
                }

                for (int i = 0; i < 18; i++) {
                    double angle = (ticks * 0.2) + (i * Math.PI / 9);
                    double radius = 6.5;
                    Location p = center.clone().add(Math.cos(angle) * radius, 0.4, Math.sin(angle) * radius);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p, 2, 0.1, 0.2, 0.1, 0.01);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 230, 255), 1.3f));
                }

                if (ticks % 8 == 0) {
                    for (Entity entity : center.getWorld().getNearbyEntities(center, 6.5, 4, 6.5)) {
                        if (entity instanceof LivingEntity living && entity != player) {
                            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 6));
                            living.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 40, 3));
                        if (canDamage(player, living)) {
                            living.damage(something, player);
}
                            living.getWorld().spawnParticle(Particle.SNOWFLAKE, living.getLocation().add(0, 1, 0), 8, 0.3, 0.4, 0.3, 0.02);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§b§lABSOLUTE ZERO!"));
    }
}
