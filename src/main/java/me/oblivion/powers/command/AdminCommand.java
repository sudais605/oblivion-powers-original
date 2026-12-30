package me.oblivion.powers.command;

import me.oblivion.powers.OblivionPowers;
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
            case "give" -> handleGive(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "info" -> handleInfo(sender, args);
            case "ability" -> handleAbility(sender, args);
            case "giveupgrader" -> handleGiveSpecial(sender, args, "upgrader");
            case "giverepairer" -> handleGiveSpecial(sender, args, "repairer");
            case "givereroller" -> handleGiveSpecial(sender, args, "reroller");
            case "reload" -> {
                plugin.getConfigManager().load();
                sender.sendMessage("§a[Oblivion] Config reloaded.");
            }
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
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
            sender.sendMessage("§cInvalid Oblivion.");
            return;
        }

        ItemManager.giveOblivion(target, type);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        data.setOblivionType(type);
        data.setUpgradeLevel(0);
        data.setDeaths(0);
        data.setCondition(100);
        plugin.getPlayerDataManager().savePlayerData(target);

        sender.sendMessage("§aGave §d" + type.getDisplayName() + " §ato §f" + target.getName());
        target.sendMessage("§d[Oblivion] §aYou received §d" + type.getDisplayName() + "§a!");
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

        sender.sendMessage("§aRemoved Oblivion from §f" + target.getName());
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
        sender.sendMessage("§7Upgrade: §f" + data.getUpgradeLevel());
        sender.sendMessage("§7Condition: §f" + data.getCondition() + "%");
        sender.sendMessage("§7Deaths: §f" + data.getDeaths() + "/10");
        sender.sendMessage("§7Broken: §f" + (data.isBroken() ? "§cYes" : "§aNo"));
    }

    private void handleAbility(CommandSender sender, String[] args) {
        if (args.length < 4 || !args[1].equalsIgnoreCase("unlock")) {
            sender.sendMessage("§cUsage: /oblivionadmin ability unlock <1-4> <player>");
            return;
        }

        int abilityNumber;
        try {
            abilityNumber = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§cAbility number must be 1-4.");
            return;
        }

        if (abilityNumber < 1 || abilityNumber > 4) {
            sender.sendMessage("§cAbility number must be 1-4.");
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
            sender.sendMessage("§cPlayer has no Oblivion.");
            return;
        }

        String taskId = type.name() + "_" + abilityNumber;
        data.completeTask(taskId);
        data.setTaskProgress(taskId, 9999);

        for (int i = 1; i < abilityNumber; i++) {
            data.completeTask(type.name() + "_" + i);
        }

        plugin.getPlayerDataManager().savePlayerData(target);

        sender.sendMessage("§aUnlocked ability #" + abilityNumber + " for " + target.getName());
        target.sendMessage("§d[Oblivion] §aAbility #" + abilityNumber + " unlocked!");
    }

    private void handleGiveSpecial(CommandSender sender, String[] args, String type) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /oblivionadmin " + args[0] + " <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return;
        }

        switch (type) {
            case "upgrader" -> target.getInventory().addItem(SpecialItems.createUpgrader());
            case "repairer" -> target.getInventory().addItem(SpecialItems.createRepairer());
            case "reroller" -> target.getInventory().addItem(SpecialItems.createReroller());
        }

        sender.sendMessage("§aGave " + type + " to " + target.getName());
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§d=== Oblivion Admin ===");
        sender.sendMessage("§e/oblivionadmin give <player> <oblivion>");
        sender.sendMessage("§e/oblivionadmin remove <player>");
        sender.sendMessage("§e/oblivionadmin info <player>");
        sender.sendMessage("§e/oblivionadmin ability unlock <1-4> <player>");
        sender.sendMessage("§e/oblivionadmin giveupgrader <player>");
        sender.sendMessage("§e/oblivionadmin giverepairer <player>");
        sender.sendMessage("§e/oblivionadmin givereroller <player>");
        sender.sendMessage("§e/oblivionadmin reload");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> list = new ArrayList<>();

        if (args.length == 1) {
            list.addAll(List.of("give", "remove", "info", "ability", "giveupgrader", "giverepairer", "givereroller", "reload"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("ability")) {
                list.add("unlock");
            } else {
                return null; // player names
            }
        } else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give")) {
                for (OblivionType t : OblivionType.values()) {
                    list.add(t.name().toLowerCase());
                }
            } else if (args[0].equalsIgnoreCase("ability") && args[1].equalsIgnoreCase("unlock")) {
                list.addAll(List.of("1", "2", "3", "4"));
            }
        } else if (args.length == 4) {
            return null; // player names
        }

        return list.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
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
    sender.sendMessage("§aStarted ceremony for " + target.getName());
}
    plugin.getCeremonyManager().startCeremony(target);
    sender.sendMessage("§aStarted ceremony for " + target.getName());
}
