package me.oblivion.powers.command;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.Ability;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.item.SpecialItems;
import me.oblivion.powers.oblivion.OblivionType;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AdminCommand implements CommandExecutor, TabCompleter {

    private final OblivionPowers plugin;

    public AdminCommand(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

        if (!sender.hasPermission("oblivion.admin")) {
            sender.sendMessage("§cYou don't have permission.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {

            case "give" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /oblivionadmin give <player> <oblivion>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                OblivionType type;
                try {
                    type = OblivionType.valueOf(args[2].toUpperCase());
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("§cInvalid Oblivion type.");
                    return true;
                }

                ItemManager.giveOblivion(target, type);
                PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
                data.setOblivionType(type);
                data.setUpgradeLevel(0);
                data.setDeaths(0);
                data.setCondition(100);
                plugin.getPlayerDataManager().savePlayerData(target);

                sender.sendMessage("§aGave §f" + type.getDisplayName() + " §ato §f" + target.getName());
                target.sendMessage("§dYou received the §f" + type.getDisplayName() + " Oblivion§d!");
            }

            case "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /oblivionadmin remove <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
                data.setOblivionType(null);
                data.setUpgradeLevel(0);
                data.setDeaths(0);
                data.setCondition(100);
                data.clearTrusted();
                plugin.getPlayerDataManager().savePlayerData(target);

                // Remove Oblivion items from inventory
                for (ItemStack item : target.getInventory().getContents()) {
                    if (item != null && ItemManager.isOblivionItem(item)) {
                        target.getInventory().remove(item);
                    }
                }

                sender.sendMessage("§aRemoved Oblivion from §f" + target.getName());
                target.sendMessage("§cYour Oblivion has been removed.");
            }

            case "info" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /oblivionadmin info <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
                sender.sendMessage("§8§m-----------------------------");
                sender.sendMessage("§d§lOblivion Info » §f" + target.getName());
                sender.sendMessage("§7Type: §f" + (data.getOblivionType() == null ? "None" : data.getOblivionType().getDisplayName()));
                sender.sendMessage("§7Upgrade Level: §f" + data.getUpgradeLevel());
                sender.sendMessage("§7Deaths: §f" + data.getDeaths());
                sender.sendMessage("§7Condition: §f" + data.getCondition() + "%");
                sender.sendMessage("§7Trusted: §f" + data.getTrustedPlayers().size());
                sender.sendMessage("§8§m-----------------------------");
            }

            case "ability" -> {
                if (args.length < 4 || !args[1].equalsIgnoreCase("unlock")) {
                    sender.sendMessage("§cUsage: /oblivionadmin ability unlock <abilityId> <player>");
                    return true;
                }

                String abilityId = args[2].toLowerCase();
                Player target = Bukkit.getPlayerExact(args[3]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                Ability ability = AbilityRegistry.getById(abilityId);
                if (ability == null) {
                    sender.sendMessage("§cAbility not found: " + abilityId);
                    return true;
                }

                PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
                // Force unlock by completing the required tasks for that ability
                // (You can adjust this logic based on your task system)
                data.getCompletedTasks().add(abilityId + "_task");
                plugin.getPlayerDataManager().savePlayerData(target);

                sender.sendMessage("§aUnlocked ability §f" + ability.getName() + " §afor §f" + target.getName());
                target.sendMessage("§dAbility unlocked: §f" + ability.getName());
            }

            case "giveupgrader", "upgrader" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can use this.");
                    return true;
                }
                player.getInventory().addItem(SpecialItems.createUpgrader());
                player.sendMessage("§aGave Upgrader.");
            }

            case "giverepairer", "repairer" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can use this.");
                    return true;
                }
                player.getInventory().addItem(SpecialItems.createRepairer());
                player.sendMessage("§aGave Repairer.");
            }

            case "givereroller", "reroller" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can use this.");
                    return true;
                }
                player.getInventory().addItem(SpecialItems.createReroller());
                player.sendMessage("§aGave Reroller.");
            }

            case "ceremony" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /oblivionadmin ceremony <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                plugin.getCeremonyManager().startCeremony(target);
                sender.sendMessage("§aStarted ceremony for §f" + target.getName());
            }

            case "reload" -> {
                plugin.reloadConfig();
                sender.sendMessage("§aConfig reloaded.");
            }

            default -> sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§8§m--------------------------------");
        sender.sendMessage("§d§lOblivion Admin Commands");
        sender.sendMessage("§f/oblivionadmin give <player> <oblivion>");
        sender.sendMessage("§f/oblivionadmin remove <player>");
        sender.sendMessage("§f/oblivionadmin info <player>");
        sender.sendMessage("§f/oblivionadmin ability unlock <id> <player>");
        sender.sendMessage("§f/oblivionadmin upgrader");
        sender.sendMessage("§f/oblivionadmin repairer");
        sender.sendMessage("§f/oblivionadmin reroller");
        sender.sendMessage("§f/oblivionadmin ceremony <player>");
        sender.sendMessage("§f/oblivionadmin reload");
        sender.sendMessage("§8§m--------------------------------");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {

        if (!sender.hasPermission("oblivion.admin")) return List.of();

        if (args.length == 1) {
            return filter(Arrays.asList(
                    "give", "remove", "info", "ability",
                    "upgrader", "repairer", "reroller",
                    "ceremony", "reload"
            ), args[0]);
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("give") || sub.equals("remove") || sub.equals("info") || sub.equals("ceremony")) {
                return null; // Player names
            }
            if (sub.equals("ability")) {
                return filter(List.of("unlock"), args[1]);
            }
        }

        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give")) {
                return filter(Arrays.stream(OblivionType.values())
                        .map(Enum::name)
                        .map(String::toLowerCase)
                        .collect(Collectors.toList()), args[2]);
            }
            if (args[0].equalsIgnoreCase("ability") && args[1].equalsIgnoreCase("unlock")) {
                return filter(AbilityRegistry.getAllIds(), args[2]);
            }
        }

        if (args.length == 4) {
            if (args[0].equalsIgnoreCase("ability") && args[1].equalsIgnoreCase("unlock")) {
                return null; // Player names
            }
        }

        return List.of();
    }

    private List<String> filter(List<String> list, String input) {
        String lower = input.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase().startsWith(lower)) {
                result.add(s);
            }
        }
        return result;
    }
}
