package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class NatureRoots extends AbstractAbility {

    public NatureRoots(OblivionPowers plugin) {
        super(plugin, "nature_roots", "Nature Roots",
                "Roots hold the enemy",
                OblivionType.NATURE, 1, 35);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(10);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        if (!canDamage(player, target)) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
            return;
        }

        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 3, 6));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 20 * 3, 128));
        target.damage(8.0, player);

        Location loc = target.getLocation();
        loc.getWorld().playSound(loc, Sound.BLOCK_GRASS_BREAK, 1f, 0.6f);
        loc.getWorld().playSound(loc, Sound.BLOCK_ROOTS_BREAK, 1f, 0.8f);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 60 || !target.isValid()) {
                    cancel();
                    return;
                }
                Location pLoc = target.getLocation().add(0, 0.2, 0);
                pLoc.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, pLoc, 3, 0.4, 0.1, 0.4, 0);
                pLoc.getWorld().spawnParticle(Particle.ITEM, pLoc, 2, 0.3, 0.1, 0.3, 0.01, new ItemStack(Material.HANGING_ROOTS));
            }
        }.runTaskTimer(plugin, 0L, 2L);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§aNature Roots!"));
    }
}
