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

public class WeaponOverdrive extends AbstractAbility {

    public WeaponOverdrive(OblivionPowers plugin) {
        super(plugin, "strength_weapon_overdrive", "Weapon Overdrive",
                "Main-hand weapon becomes available in offhand + auto criticals for 10 seconds",
                OblivionType.STRENGTH, 2, 65);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 10, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 20 * 10, 1));

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1.8f);
        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 40, 0.6, 0.6, 0.6, 0.15);

        // Visual aura for duration
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 200 || !player.isOnline()) {
                    cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, player.getLocation().add(0, 1, 0), 2, 0.4, 0.4, 0.4, 0);
            }
        }.runTaskTimer(plugin, 0L, 4L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cWeapon Overdrive activated!"));
    }
}
