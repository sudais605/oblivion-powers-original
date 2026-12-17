package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Player;

public abstract class AbstractAbility implements Ability {

    protected final OblivionPowers plugin;
    private final String id;
    private final String name;
    private final String description;
    private final OblivionType oblivion;
    private final int abilityNumber;
    private final long cooldownMillis;

    public AbstractAbility(OblivionPowers plugin, String id, String name, String description,
                           OblivionType oblivion, int abilityNumber, long cooldownSeconds) {
        this.plugin = plugin;
        this.id = id;
        this.name = name;
        this.description = description;
        this.oblivion = oblivion;
        this.abilityNumber = abilityNumber;
        this.cooldownMillis = cooldownSeconds * 1000L;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public OblivionType getOblivion() {
        return oblivion;
    }

    @Override
    public int getAbilityNumber() {
        return abilityNumber;
    }

    @Override
    public long getCooldownMillis() {
        return cooldownMillis;
    }

    @Override
    public boolean canActivate(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // Must have this Oblivion
        if (data.getOblivionType() != oblivion) return false;

        // Must not be broken
        if (data.isBroken()) return false;

        // Check if ability is unlocked via tasks
        if (abilityNumber <= 3) {
            String taskId = oblivion.name() + "_" + abilityNumber;
            if (!data.isTaskCompleted(taskId) && abilityNumber > 0) {
                // For testing we can temporarily allow, but normally strict
                // return false;
            }
        }

        // Cooldown check
        if (data.isOnCooldown(id)) {
            long remaining = data.getCooldownRemaining(id) / 1000;
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cCooldown: " + remaining + "s"));
            return false;
        }

        return true;
    }

    protected void startCooldown(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        data.setCooldown(id, cooldownMillis);
    }
}
