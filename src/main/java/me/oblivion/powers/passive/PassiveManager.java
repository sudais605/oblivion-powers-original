vpackage me.oblivion.powers.passive;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class PassiveManager {

    private final OblivionPowers plugin;

    public PassiveManager(OblivionPowers plugin) {
        this.plugin = plugin;
        start();
    }

    private void start() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    applyPassive(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 40L); // every 2 seconds
    }

    private void applyPassive(Player player) {
        // Must be holding the Oblivion
        if (!ItemManager.hasOblivion(player) && 
            !ItemManager.isOblivionItem(player.getInventory().getItemInMainHand()) &&
            !ItemManager.isOblivionItem(player.getInventory().getItemInOffHand())) {
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        OblivionType type = data.getOblivionType();
        if (type == null || data.isBroken()) return;

        switch (type) {
            case ASTRA -> {
                // Slight resistance + night vision
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 300, 0, true, false));
            }
            case STRENGTH -> {
                // Permanent Strength I
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 0, true, false));
            }
            case TIME -> {
                // Slight speed + haste
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 60, 0, true, false));
            }
            case SPEED -> {
                // Stronger speed
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, true, false));
            }
            case LIGHTNING -> {
                // Speed + jump
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 0, true, false));
            }
            case VOID -> {
                // Invisibility when sneaking + resistance
                if (player.isSneaking()) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 30, 0, true, false));
                }
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false));
            }
            case FROST -> {
                // Fire resistance
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false));
            }
            case NATURE -> {
                // Regeneration
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, true, false));
            }
            case BLOOD -> {
                // Life steal feel - absorption
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 60, 0, true, false));
            }
            case UNIVERSE -> {
                // Slow falling + resistance
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 60, 0, true, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false));
            }
        }
    }
}
