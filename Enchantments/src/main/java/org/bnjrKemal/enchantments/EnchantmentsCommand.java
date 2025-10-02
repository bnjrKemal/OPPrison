package org.bnjrKemal.enchantments;

import org.bnjrKemal.enchantments.Enchants.JackHammer;
import org.bnjrKemal.enchantments.Utils.Refund;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EnchantmentsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String @NotNull [] args) {

        if (args.length == 0) {
            sender.sendMessage("§eUsage:");
            sender.sendMessage("§e/enchantments upgrade <enchantName>");
            sender.sendMessage("§e/enchantments level <enchantName>");
            sender.sendMessage("§e/enchantments add <player> <enchantName> <amount>");
            sender.sendMessage("§e/enchantments remove <player> <enchantName> <amount>");
            sender.sendMessage("§e/enchantments set <player> <enchantName> <level>");
            sender.sendMessage("§e/enchantments refund <player> <enchantName>");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "refund" -> {
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /enchantments refund <player> <enchantName>");
                    return true;
                }
                String targetName = args[1];
                Player target = Bukkit.getPlayerExact(targetName);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found: " + targetName);
                    return true;
                }
                String enchantName = args[2].toLowerCase();
                boolean success = Refund.refund(target.getUniqueId(), enchantName);
                if (success) {
                    sender.sendMessage("§aRefunded " + enchantName + " for " + targetName);
                } else {
                    sender.sendMessage("§cRefund failed for " + enchantName + " on " + targetName);
                }
                return true;
            }
            case "upgrade" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can use this command.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /enchantments upgrade <enchantName>");
                    return true;
                }
                String enchantName = args[1].toLowerCase();
                int currentLevel = Database.getEnchantLevel(player.getUniqueId(), enchantName);

                boolean success;
                if ("jackhammer".equals(enchantName)) {
                    success = JackHammer.upgrade(player.getUniqueId(), currentLevel);
                } else {
                    player.sendMessage("§cUnknown enchantment: " + enchantName);
                    return true;
                }

                if (success) {
                    player.sendMessage("§aSuccessfully upgraded " + enchantName + " to level " + (currentLevel + 1));
                } else {
                    player.sendMessage("§cUpgrade failed. Check your balance or requirements.");
                }
                return true;
            }
            case "level" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can use this command.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /enchantments level <enchantName>");
                    return true;
                }
                String enchantName = args[1].toLowerCase();
                int level = Database.getEnchantLevel(player.getUniqueId(), enchantName);
                sender.sendMessage("§eYour " + enchantName + " level is: §a" + level);
                return true;
            }
            case "add", "remove", "set" -> {
                if (args.length < 4) {
                    sender.sendMessage("§cUsage: /enchantments " + sub + " <player> <enchantName> <amount>");
                    return true;
                }

                String targetName = args[1];
                Player target = Bukkit.getPlayerExact(targetName);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found: " + targetName);
                    return true;
                }

                String enchantName = args[2].toLowerCase();
                int amount;
                try {
                    amount = Integer.parseInt(args[3]);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cAmount/Level must be a valid number.");
                    return true;
                }

                int currentLevel = Database.getEnchantLevel(target.getUniqueId(), enchantName);
                int newLevel;

                switch (sub) {
                    case "add" -> {
                        newLevel = currentLevel + amount;
                        Database.setEnchantLevel(target.getUniqueId(), enchantName, newLevel);
                        sender.sendMessage("§aAdded " + amount + " levels to " + targetName + "'s " + enchantName + ". New level: " + newLevel);
                    }
                    case "remove" -> {
                        newLevel = currentLevel - amount;
                        if (newLevel < 0) newLevel = 0;
                        Database.setEnchantLevel(target.getUniqueId(), enchantName, newLevel);
                        sender.sendMessage("§aRemoved " + amount + " levels from " + targetName + "'s " + enchantName + ". New level: " + newLevel);
                    }
                    case "set" -> {
                        if (amount < 0) {
                            sender.sendMessage("§cLevel cannot be negative.");
                            return true;
                        }
                        newLevel = amount;
                        Database.setEnchantLevel(target.getUniqueId(), enchantName, newLevel);
                        sender.sendMessage("§aSet " + targetName + "'s " + enchantName + " level to " + newLevel);
                    }
                }
                return true;
            }
            default -> {
                sender.sendMessage("§cUnknown subcommand.");
                sender.sendMessage("§eUsage:");
                sender.sendMessage("§e/enchantments upgrade <enchantName>");
                sender.sendMessage("§e/enchantments level <enchantName>");
                sender.sendMessage("§e/enchantments add <player> <enchantName> <amount>");
                sender.sendMessage("§e/enchantments remove <player> <enchantName> <amount>");
                sender.sendMessage("§e/enchantments set <player> <enchantName> <level>");
                sender.sendMessage("§e/enchantments refund <player> <enchantName>");
                return true;
            }
        }
    }
}
