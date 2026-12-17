package me.oblivion.powers.ability.impl;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.AbstractAbility;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class AutoCritical extends AbstractAbility {

    public AutoCritical(OblivionPowers plugin) {
        super(plugin, "strength_auto_critical", "Auto Critical",
                "After 5 consecutive hits, gain automatic critical attacks for 10 seconds",
                OblivionType.STRENGTH, 1, 50);
    }

    @Override
    public void activate(Player player) {
        // Temporary version - full combo tracking will be added later
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 10, 0));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1f, 0.8f);
        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.1);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§cAuto Critical activated!"));
    }
}
