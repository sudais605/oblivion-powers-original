package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class Regeneration extends AbstractAbility {

    public Regeneration(OblivionPowers plugin) {
        super(plugin, "nature_regeneration", "Regeneration",
                "Rapidly regenerate health",
                OblivionType.NATURE, 2, 45);
    }

    @Override
    public void activate(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 8, 2));
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 8, 1));

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GRASS_PLACE, 1f, 0.8f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 25, 0.5, 0.6, 0.5, 0);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.5, 0), 8, 0.4, 0.4, 0.4, 0);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§aRegeneration!"));
    }
}
