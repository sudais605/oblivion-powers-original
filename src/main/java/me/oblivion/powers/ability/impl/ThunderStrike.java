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
                "Strike the target with lightning",
                OblivionType.LIGHTNING, 1, 30);
    }

    @Override
    public void activate(Player player) {
        Entity targetEntity = player.getTargetEntity(15);

        if (!(targetEntity instanceof LivingEntity target) || targetEntity == player) {
            // Strike in front if no target
            Location loc = player.getLocation().add(player.getLocation().getDirection().multiply(6));
            loc.setY(player.getWorld().getHighestBlockYAt(loc) + 1);
            strike(player, loc);
        } else {
            if (!canDamage(player, target)) {
                player.sendActionBar(net.kyori.adventure.text.Component.text("§cCannot damage trusted player!"));
                return;
            }
            strike(player, target.getLocation());
            target.damage(10.0, player);
        }

        startCooldown(player);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§eThunder Strike!"));
    }

    private void strike(Player player, Location loc) {
        loc.getWorld().strikeLightningEffect(loc);
        loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc, 40, 0.5, 1.2, 0.5, 0.15);
        loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 1f, 1.1f);
        loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.7f, 1.3f);

        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 2.5, 3, 2.5)) {
            if (entity instanceof LivingEntity living && entity != player && canDamage(player, living)) {
                living.damage(7.0, player);
            }
        }
    }
}
