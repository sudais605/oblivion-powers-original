package me.oblivion.powers.command;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.ability.Ability;
import me.oblivion.powers.ability.AbilityRegistry;
import me.oblivion.powers.data.PlayerData;
import me.oblivion.powers.item.ItemManager;
import me.oblivion.powers.oblivion.OblivionType;
import me.oblivion.powers.task.TaskRegistry;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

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
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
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
            case "ability" -> handleAbility(sender, args);
            case "give" -> handleGive(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "info" -> handleInfo(sender, args);
            case "reload" -> {
                plugin.getConfigManager().load();
                sender.sendMessage("§a[Oblivion] Config reloaded.");
            }
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleAbility(CommandSender sender, String[] args) {
        // /oblivionadmin ability unlock <abilityNumber> <player>
        if (args.length < 4 || !args[1].equalsIgnoreCase("unlock")) {
            sender.sendMessage("§cUsage: /oblivionadmin ability unlock <1-4> <player>");
            return;
        }

        int abilityNumber;
        try {
            abilityNumber = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cAbility number must be 1, 2, 3 or 4.");
            return;
        }

        if (abilityNumber < 1 || abilityNumber > 4) {
            sender.sendMessage("§cAbility number must be between 1 and 4.");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[3]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        OblivionType type = data.getOblivionType();

        if (type == null) {
            sender.sendMessage("§c" + target.getName() + " does not have an Oblivion.");
            return;
        }

        // Complete the corresponding task so ability unlocks
        String taskId = type.name() + "_" + abilityNumber;
        data.completeTask(taskId);
        data.setTaskProgress(taskId, 9999); // force complete

        // Also complete previous tasks if needed
        for (int i = 1; i < abilityNumber; i++) {
            String prev = type.name() + "_" + i;
            data.completeTask(prev);
        }

        plugin.getPlayerDataManager().savePlayerData(target);

        sender.sendMessage("§a[Oblivion] Unlocked ability §e#" + abilityNumber + " §afor §f" + target.getName());
        target.sendMessage("§d[Oblivion] §aYour ability #" + abilityNumber + " has been unlocked by an admin!");
    }

    private void handleGive(CommandSender sender, String[] args) {
        // /oblivionadmin give <player> <oblivion>
        if (args.length < 3) {
            sender.sendMessage("§cUsage: /oblivionadmin give <player> <oblivion>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return;
        }

        OblivionType type = OblivionType.fromString(args[2]);
        if (type == null) {
            sender.sendMessage("§cInvalid Oblivion. Available: " +
                    Arrays.stream(OblivionType.values()).map(Enum::name).collect(Collectors.joining(", ")));
            return;
        }

        ItemManager.giveOblivion(target, type);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        data.setOblivionType(type);
        data.setUpgradeLevel(0);
        data.setDeaths(0);
        data.setCondition(100);
        plugin.getPlayerDataManager().savePlayerData(target);

        sender.sendMessage("§a[Oblivion] Gave §d" + type.getDisplayName() + " §ato §f" + target.getName());
        target.sendMessage("§d[Oblivion] §aYou received §d" + type.getDisplayName() + " Oblivion§a!");
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /oblivionadmin remove <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return;
        }

        ItemManager.removeOblivion(target);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        data.setOblivionType(null);
        plugin.getPlayerDataManager().savePlayerData(target);

        sender.sendMessage("§a[Oblivion] Removed Oblivion from §f" + target.getName());
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /oblivionadmin info <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);

        sender.sendMessage("§d=== Oblivion Info: §f" + target.getName() + " §d===");
        sender.sendMessage("§7Oblivion: §f" + (data.getOblivionType() != null ? data.getOblivionType().getDisplayName() : "None"));
        sender.sendMessage("§7Upgrade Level: §f" + data.getUpgradeLevel());
        sender.sendMessage("§7Condition: §f" + data.getCondition() + "%");
        sender.sendMessage("§7Deaths: §f" + data.getDeaths() + "/10");
        sender.sendMessage("§7Broken: §f" + (data.isBroken() ? "§cYes" : "§aNo"));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§d=== Oblivion Admin Commands ===");
        sender.sendMessage("§e/oblivionadmin give <player> <oblivion>");
        sender.sendMessage("§e/oblivionadmin remove <player>");
        sender.sendMessage("§e/oblivionadmin ability unlock <1-4> <player>");
        sender.sendMessage("§e/oblivionadmin info <player>");
        sender.sendMessage("§e/oblivionadmin reload");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(List.of("give", "remove", "ability", "info", "reload"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("ability")) {
                completions.add("unlock");
            } else if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("info")) {
                return null; // player names
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("ability") && args[1].equalsIgnoreCase("unlock")) {
                completions.addAll(List.of("1", "2", "3", "4"));
            } else if (args[0].equalsIgnoreCase("give")) {
                for (OblivionType type : OblivionType.values()) {
                    completions.add(type.name().toLowerCase());
                }
            }
        } else if (args.length == 4) {
            if (args[0].equalsIgnoreCase("ability") && args[1].equalsIgnoreCase("unlock")) {
                return null; // player names
            }
        }

        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
    }
}
