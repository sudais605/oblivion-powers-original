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

public class TimeFreeze extends AbstractAbility {

    public TimeFreeze(OblivionPowers plugin) {
        super(plugin, "time_freeze", "Time Freeze",
                "Freeze nearby enemies in time",
                OblivionType.TIME, 2, 50);
    }

    @Override
    public void activate(Player player) {
        Location center = player.getLocation();
        player.getWorld().playSound(center, Sound.BLOCK_GLASS_BREAK, 1f, 0.6f);
        player.getWorld().playSound(center, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.9f, 0.8f);

        for (Entity entity : center.getWorld().getNearbyEntities(center, 6, 4, 6)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 4, 7));
                living.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 20 * 4, 128));
                living.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 20 * 4, 4));
                living.getWorld().spawnParticle(Particle.DUST, living.getLocation().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 200, 255), 1.2f));
            }
        }

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 40) {
                    cancel();
                    return;
                }
                for (int i = 0; i < 8; i++) {
                    double angle = (ticks * 0.2) + (i * Math.PI / 4);
                    Location p = center.clone().add(Math.cos(angle) * 5.5, 0.5, Math.sin(angle) * 5.5);
                    p.getWorld().spawnParticle(Particle.DUST, p, 1, 0, 0, 0, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(80, 180, 255), 1.1f));
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bTime Freeze!"));
    }
}
