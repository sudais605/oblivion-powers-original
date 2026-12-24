package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class AutoCritical extends AbstractAbility {

    public AutoCritical(OblivionPowers plugin) {
        super(plugin, "strength_auto_critical", "Auto Critical",
                "Automatic critical hits for 10 seconds",
                OblivionType.STRENGTH, 1, 50);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 10, 1));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.2f, 1.0f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.8f, 0.9f);
        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0.15);

        // Countdown on action bar
        new BukkitRunnable() {
            int timeLeft = 10;

            @Override
            public void run() {
                if (timeLeft <= 0 || !player.isOnline()) {
                    player.sendActionBar(net.kyori.adventure.text.Component.text("§7Auto Critical ended"));
                    cancel();
                    return;
                }
                player.sendActionBar(net.kyori.adventure.text.Component.text("§cAuto Critical §e" + timeLeft + "s"));
                timeLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        startCooldown(player);
    }
}
