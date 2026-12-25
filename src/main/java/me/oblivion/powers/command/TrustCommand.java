package me.oblivion.powers.command;

import me.oblivion.powers.OblivionPowers;
import me.oblivion.powers.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TrustCommand implements CommandExecutor, TabCompleter {

    private final OblivionPowers plugin;

    public TrustCommand(OblivionPowers plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        switch (sub) {
            case "add" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /trust add <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage("§cPlayer not found.");
                    return true;
                }
                if (target.equals(player)) {
                    player.sendMessage("§cYou cannot trust yourself.");
                    return true;
                }
                if (data.isTrusted(target.getUniqueId())) {
                    player.sendMessage("§e" + target.getName() + " is already trusted.");
                    return true;
                }
                data.addTrusted(target.getUniqueId());
                plugin.getPlayerDataManager().savePlayerData(player);
                player.sendMessage("§aTrusted §f" + target.getName());
                target.sendMessage("§a" + player.getName() + " §7has trusted you.");
            }
            case "remove" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /trust remove <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    // Try offline by name from trusted list
                    UUID found = null;
                    for (UUID uuid : data.getTrustedPlayers()) {
                        String name = Bukkit.getOfflinePlayer(uuid).getName();
                        if (name != null && name.equalsIgnoreCase(args[1])) {
                            found = uuid;
                            break;
                        }
                    }
                    if (found == null) {
                        player.sendMessage("§cPlayer not found in your trust list.");
                        return true;
                    }
                    data.removeTrusted(found);
                    plugin.getPlayerDataManager().savePlayerData(player);
                    player.sendMessage("§cRemoved trust.");
                    return true;
                }
                if (!data.isTrusted(target.getUniqueId())) {
                    player.sendMessage("§e" + target.getName() + " is not trusted.");
                    return true;
                }
                data.removeTrusted(target.getUniqueId());
                plugin.getPlayerDataManager().savePlayerData(player);
                player.sendMessage("§cUntrusted §f" + target.getName());
            }
            case "list" -> {
                if (data.getTrustedPlayers().isEmpty()) {
                    player.sendMessage("§7You have no trusted players.");
                    return true;
                }
                player.sendMessage("§d=== Trusted Players ===");
                for (UUID uuid : data.getTrustedPlayers()) {
                    String name = Bukkit.getOfflinePlayer(uuid).getName();
                    player.sendMessage("§7- §f" + (name != null ? name : uuid.toString()));
                }
            }
            default -> sendHelp(player);
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§d=== Trust Commands ===");
        player.sendMessage("§e/trust add <player> §7- Trust a player");
        player.sendMessage("§e/trust remove <player> §7- Remove trust");
        player.sendMessage("§e/trust list §7- View trusted players");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            list.addAll(List.of("add", "remove", "list"));
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("add") || args[0].equalsIgnoreCase("remove"))) {
            return null; // player names
        }
        return list.stream()
                .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
                .collect(Collectors.toList());
    }
}
