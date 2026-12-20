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

public class ThunderStrike extends AbstractAbility {

    public ThunderStrike(OblivionPowers plugin) {
        super(plugin, "lightning_thunder_strike", "Thunder Strike",
                "Strike the aimed location with lightning",
                OblivionType.LIGHTNING, 1, 35);
    }

    @Override
    public void activate(Player player) {
        Location target = player.getTargetBlockExact(25) != null
                ? player.getTargetBlockExact(25).getLocation().add(0.5, 0, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(15));

        // Strike lightning (visual + damage)
        target.getWorld().strikeLightningEffect(target); // visual only first

        // Actual damage
        for (Entity entity : target.getWorld().getNearbyEntities(target, 2.5, 3, 2.5)) {
            if (entity instanceof LivingEntity living && entity != player) {
                living.damage(10.0, player);
            }
        }

        target.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, target.add(0, 1, 0), 40, 0.6, 1, 0.6, 0.1);
        target.getWorld().playSound(target, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.8f, 1.2f);
        target.getWorld().playSound(target, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1f, 1.0f);

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§eThunder Strike!"));
    }
}
