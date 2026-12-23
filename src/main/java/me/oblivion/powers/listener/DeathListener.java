package me.oblivion.powers.listener;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DeathListener implements Listener {

    private final OblivionPowers plugin;

    public DeathListener(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        if (data.getOblivionType() == null) return;

        int deaths = data.getDeaths() + 1;
        if (deaths > 10) deaths = 10;

        data.setDeaths(deaths);
        data.setCondition(Math.max(0, 100 - (deaths * 10)));

        // Update item
        ItemStackUpdate(player, data);

        if (deaths >= 10) {
            player.sendMessage("§c§lYour Oblivion is permanently broken! Use a Repairer.");
            player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, Integer.MAX_VALUE, 0, false, false));
        } else {
            player.sendMessage("§cOblivion weakened! Deaths: §e" + deaths + "/10 §c| Condition: §e" + data.getCondition() + "%");
        }

        plugin.getPlayerDataManager().savePlayerData(player);
    }

    private void ItemStackUpdate(Player player, PlayerData data) {
        // Simple way - remove and re-give with updated values later
        // For now just data is updated
    }
}
