package me.oblivion.powers.ability;

import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;

public interface Ability {

    String getId();

    String getName();

    String getDescription();

    OblivionType getOblivion();

    int getAbilityNumber(); // 1, 2, 3 or 4

    long getCooldownMillis();

    boolean canActivate(Player player);

    void activate(Player player);
}
