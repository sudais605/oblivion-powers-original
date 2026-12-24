package me.oblivion.powers.listener;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.item.OblivionItem;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.util.PDCUtil;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class SpecialItemListener implements Listener {

    private final OblivionPowers plugin;
    private final Set<UUID> rerolling = new HashSet<>();

    public SpecialItemListener(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String type = PDCUtil.getSpecialItem(item);
        if (type == null) return;

        event.setCancelled(true);

        switch (type) {
            case "UPGRADER" -> useUpgrader(player, item);
            case "REPAIRER" -> useRepairer(player, item);
                    for (int i = 0; i < types.length; i++) {
            final OblivionType currentType = types[i];
            double angle = Math.toRadians(i * 36);
            Location loc = start.clone().add(Math.cos(angle) * 2.8, 2.2, Math.sin(angle) * 2.8);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.getEquipment().setHelmet(new ItemStack(currentType.getDefaultMaterial()));
                as.setCustomNameVisible(true);
                as.customName(net.kyori.adventure.text.Component.text(currentType.getDisplayName())
                        .color(net.kyori.adventure.text.format.NamedTextColor.LIGHT_PURPLE));
            });
            stands.add(stand);
        }
        }
    }

    private void useUpgrader(Player player, ItemStack item) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.getOblivionType() == null) {
            player.sendMessage("§cYou don't have an Oblivion!");
            return;
        }

        int level = data.getUpgradeLevel();
        if (level >= 2) {
            player.sendMessage("§cAlready fully upgraded!");
            return;
        }

        data.setUpgradeLevel(level + 1);
        item.setAmount(item.getAmount() - 1);

        // Update the actual Oblivion item in inventory
        updateOblivionItem(player, data);

        plugin.getPlayerDataManager().savePlayerData(player);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.1f);
        player.sendMessage("§a§lOblivion upgraded to Level " + data.getUpgradeLevel() + "!");
    }

    private void useRepairer(Player player, ItemStack item) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.getOblivionType() == null) {
            player.sendMessage("§cYou don't have an Oblivion!");
            return;
        }

        int deaths = data.getDeaths();
        if (deaths <= 0) {
            player.sendMessage("§aAlready at full condition!");
            return;
        }

        int newDeaths = Math.max(0, deaths - 2);
        data.setDeaths(newDeaths);
        data.setCondition(100 - (newDeaths * 10));

        if (newDeaths < 10) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }

        item.setAmount(item.getAmount() - 1);
        updateOblivionItem(player, data);
        plugin.getPlayerDataManager().savePlayerData(player);

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 1.3f);
        player.sendMessage("§a§lRepaired! Deaths: §e" + newDeaths + "/10");
    }

    private void useReroller(Player player, ItemStack item) {
        if (rerolling.contains(player.getUniqueId())) {
            player.sendMessage("§cAlready rerolling!");
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        rerolling.add(player.getUniqueId());
        item.setAmount(item.getAmount() - 1);

        // Lift player
        Location start = player.getLocation();
        player.setVelocity(new Vector(0, 1.1, 0));
        player.setAllowFlight(true);
        player.setFlying(true);

        // Spawn all 10 Oblivions orbiting in front
        List<ArmorStand> stands = new ArrayList<>();
        OblivionType[] types = OblivionType.values();

        for (int i = 0; i < types.length; i++) {
            double angle = Math.toRadians(i * 36);
            Location loc = start.clone().add(Math.cos(angle) * 2.8, 2.2, Math.sin(angle) * 2.8);

            ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setVisible(false);
                as.setGravity(false);
                as.setMarker(true);
                as.setSmall(true);
                as.getEquipment().setHelmet(new ItemStack(types[i].getDefaultMaterial()));
                as.setCustomNameVisible(true);
                as.customName(net.kyori.adventure.text.Component.text(types[i].getDisplayName())
                        .color(net.kyori.adventure.text.format.NamedTextColor.LIGHT_PURPLE));
            });
            stands.add(stand);
        }

        player.getWorld().playSound(start, Sound.BLOCK_BEACON_ACTIVATE, 1f, 0.8f);
        player.sendActionBar(net.kyori.adventure.text.Component.text("§dRerolling..."));

        // Orbit animation for 3 seconds
        new BukkitRunnable() {
            double rot = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60) { // 3 seconds
                    // Select random
                    OblivionType selected = types[ThreadLocalRandom.current().nextInt(types.length)];
                    if (data.getOblivionType() != null) {
                        while (selected == data.getOblivionType()) {
                            selected = types[ThreadLocalRandom.current().nextInt(types.length)];
                        }
                    }

                    // Cleanup
                    for (ArmorStand s : stands) if (s.isValid()) s.remove();
                    player.setFlying(false);
                    player.setAllowFlight(false);
                    player.teleport(start);
                    rerolling.remove(player.getUniqueId());

                    // Give new Oblivion
                    ItemManager.removeOblivion(player);
                    ItemManager.giveOblivion(player, selected);
                    data.setOblivionType(selected);
                    data.setUpgradeLevel(0);
                    data.setDeaths(0);
                    data.setCondition(100);
                    plugin.getPlayerDataManager().savePlayerData(player);

                    player.getWorld().playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
                    player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 40, 0.5, 0.8, 0.5, 0.1);
                    player.sendMessage("§d§lYou received §f" + selected.getDisplayName() + " Oblivion§d!");
                    cancel();
                    return;
                }

                rot += 0.13;
                Location center = player.getLocation().add(0, 2.0, 0);

                for (int i = 0; i < stands.size(); i++) {
                    ArmorStand stand = stands.get(i);
                    if (!stand.isValid()) continue;
                    double angle = rot + Math.toRadians(i * 36);
                    Location newLoc = center.clone().add(Math.cos(angle) * 2.8, 0, Math.sin(angle) * 2.8);
                    stand.teleport(newLoc);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void updateOblivionItem(Player player, PlayerData data) {
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (ItemManager.isOblivionItem(item)) {
                ItemStack newItem = OblivionItem.create(
                        data.getOblivionType(),
                        data.getUpgradeLevel(),
                        data.getDeaths(),
                        data.getCondition(),
                        player
                );
                player.getInventory().setItem(i, newItem);
                break;
            }
        }
    }
}
