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

public class Regeneration extends AbstractAbility {

    public Regeneration(OblivionPowers plugin) {
        super(plugin, "nature_regeneration", "Regeneration",
                "Give the player temporary regeneration",
                OblivionType.NATURE, 2, 60);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 8, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 8, 0));

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.4f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 160 || !player.isOnline()) {
                    cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                        player.getLocation().add(0, 1.2, 0), 2, 0.4, 0.5, 0.4, 0);
            }
        }.runTaskTimer(plugin, 0L, 4L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§aRegeneration activated!"));
    }
}
