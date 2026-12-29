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

public class IcePrison extends AbstractAbility {

    public IcePrison(OblivionPowers plugin) {
        super(plugin, "frost_ice_prison", "Ice Prison",
                "Trap an enemy in ice",
                OblivionType.FROST, 2, 40);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(12);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        if (!canDamage(player, target)) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
            return;
        }

        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 4, 6));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 20 * 4, 128));
        target.damage(6.0, player);

        Location loc = target.getLocation();
        loc.getWorld().playSound(loc, Sound.BLOCK_GLASS_BREAK, 1f, 0.6f);
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT_FREEZE, 0.9f, 0.8f);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 80 || !target.isValid()) {
                    cancel();
                    return;
                }
                Location pLoc = target.getLocation().add(0, 1, 0);
                pLoc.getWorld().spawnParticle(Particle.SNOWFLAKE, pLoc, 6, 0.4, 0.5, 0.4, 0.02);
                pLoc.getWorld().spawnParticle(Particle.DUST, pLoc, 2, 0.3, 0.4, 0.3, 0,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(180, 230, 255), 1.1f));
            }
        }.runTaskTimer(plugin, 0L, 2L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bIce Prison!"));
    }
}
