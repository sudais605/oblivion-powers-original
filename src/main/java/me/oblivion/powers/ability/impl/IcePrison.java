package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class IcePrison extends AbstractAbility {

    public IcePrison(OblivionPowers plugin) {
        super(plugin, "frost_ice_prison", "Ice Prison",
                "Trap yourself and the target inside a temporary ice prison",
                OblivionType.FROST, 2, 65);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(8);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cNo target found!"));
            return;
        }

        Location center = player.getLocation().add(target.getLocation()).multiply(0.5); // midpoint
        center.setY(Math.min(player.getLocation().getY(), target.getLocation().getY()));

        List<Block> iceBlocks = new ArrayList<>();
        List<Material> originalTypes = new ArrayList<>();

        // Create ice cage (5x5x4)
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 0; y <= 3; y++) {
                    // Only walls + roof
                    if (Math.abs(x) == 2 || Math.abs(z) == 2 || y == 3) {
                        Block block = center.clone().add(x, y, z).getBlock();
                        if (block.getType().isAir() || block.getType() == Material.SNOW || block.getType() == Material.SHORT_GRASS) {
                            originalTypes.add(block.getType());
                            iceBlocks.add(block);
                            block.setType(Material.ICE);
                        }
                    }
                }
            }
        }

        // Trap both
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 5, 2));
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 5, 3));
        target.damage(4.0, player);

        player.getWorld().playSound(center, Sound.BLOCK_GLASS_BREAK, 1f, 0.6f);
        player.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 1.5, 0), 40, 1.5, 1, 1.5, 0.05);

        // Restore after 5 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                for (int i = 0; i < iceBlocks.size(); i++) {
                    Block block = iceBlocks.get(i);
                    if (block.getType() == Material.ICE) {
                        block.setType(originalTypes.get(i));
                    }
                }
                center.getWorld().playSound(center, Sound.BLOCK_GLASS_BREAK, 0.8f, 1.2f);
            }
        }.runTaskLater(plugin, 20 * 5);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§bIce Prison!"));
    }
}
