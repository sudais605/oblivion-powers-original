package me.oblivion.powers.ability;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.entity.Entity;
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

        if (data.getOblivionType() != oblivion) return false;

        if (data.isBroken()) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cYour Oblivion is broken!"));
            return false;
        }

        // Task lock for ability 1, 2, 3
        if (abilityNumber >= 1 && abilityNumber <= 3) {
            String taskId = oblivion.name() + "_" + abilityNumber;
            if (!data.isTaskCompleted(taskId)) {
                player.sendActionBar(net.kyori.adventure.text.Component.text("§cComplete the task first to unlock this ability!"));
                return false;
            }
        }

        // Ability 4 requires Upgrade Level 2
        if (abilityNumber == 4 && data.getUpgradeLevel() < 2) {
            player.sendActionBar(net.kyori.adventure.text.Component.text("§cRequires Upgrade Level 2!"));
            return false;
        }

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

    // Trust check
    protected boolean canDamage(Player owner, Entity target) {
        return me.oblivion.powers.util.TrustUtil.shouldDamage(owner, target);
    }
}
