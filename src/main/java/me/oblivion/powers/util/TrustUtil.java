package me.oblivion.powers.util;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class TrustUtil {

    public static boolean isTrustedBy(Player owner, Entity target) {
        if (!(target instanceof Player targetPlayer)) return false;
        PlayerData data = OblivionPowers.getInstance().getPlayerDataManager().getPlayerData(owner);
        return data.isTrusted(targetPlayer.getUniqueId());
    }

    public static boolean shouldDamage(Player owner, Entity target) {
        return !isTrustedBy(owner, target);
    }
}
