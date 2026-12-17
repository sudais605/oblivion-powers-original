package me.oblivion.powers.data;

import me.oblivion.powers.OblivionPowers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {

    private final OblivionPowers plugin;
    private final Storage storage;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public PlayerDataManager(OblivionPowers plugin) {
        this.plugin = plugin;
        this.storage = new Storage(plugin);
    }

    public PlayerData getPlayerData(UUID uuid) {
        return cache.computeIfAbsent(uuid, storage::loadPlayerData);
    }

    public PlayerData getPlayerData(Player player) {
        return getPlayerData(player.getUniqueId());
    }

    public void savePlayerData(UUID uuid) {
        PlayerData data = cache.get(uuid);
        if (data != null) {
            storage.savePlayerData(data);
        }
    }

    public void savePlayerData(Player player) {
        savePlayerData(player.getUniqueId());
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            savePlayerData(uuid);
        }
    }

    public void unloadPlayer(UUID uuid) {
        PlayerData data = cache.remove(uuid);
        if (data != null) {
            storage.savePlayerData(data);
        }
    }

    public void unloadPlayer(Player player) {
        unloadPlayer(player.getUniqueId());
    }

    public void loadOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            getPlayerData(player);
        }
    }

    public Storage getStorage() {
        return storage;
    }
}
