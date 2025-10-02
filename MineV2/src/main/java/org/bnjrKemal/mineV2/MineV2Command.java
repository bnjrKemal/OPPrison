package org.bnjrKemal.mineV2;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MineV2Command implements CommandExecutor, TabCompleter {

    private static final List<String> PLAYER_COMMANDS = Arrays.asList("create", "teleport", "reset", "delete");
    private static final List<String> ADMIN_COMMANDS = Arrays.asList("create", "teleport", "reset", "delete", "expand", "reload");

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @Nullable [] args) {

        if (Objects.requireNonNull(args).length == 0) {
            sender.sendMessage("§cUsage: /mine <create|teleport|reset|delete|expand|reload>");
            return true;
        }

        String sub = args[0].toLowerCase();

        boolean isPlayer = sender instanceof Player;
        boolean isAdmin = sender.hasPermission("mine.admin");
        boolean isUser = sender.hasPermission("mine.use");

        if (!isAdmin && !PLAYER_COMMANDS.contains(sub)) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }
        if (isAdmin && !ADMIN_COMMANDS.contains(sub)) {
            sender.sendMessage("§cUnknown admin subcommand.");
            return true;
        }

        switch (sub) {
            case "reload" -> {
                if (!isAdmin) return deny(sender);
                MineV2.getInstance().getConfigManager().reload();
                sender.sendMessage("§aConfiguration and messages reloaded.");
            }

            case "teleport" -> {
                if (!isUser && !isAdmin) return deny(sender);
                if (!isPlayer && args.length < 2) {
                    sender.sendMessage("§cConsole must provide a player.");
                    return true;
                }

                Player executor = isPlayer ? (Player) sender : null;
                OfflinePlayer target = args.length >= 2 ? Bukkit.getOfflinePlayer(args[1]) : executor;

                if (!target.hasPlayedBefore()) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                if (executor == null) {
                    sender.sendMessage("§cConsole cannot teleport.");
                    return true;
                }



                executor.teleport(MineV2.getInstance().getDatabaseManager().getPlayerMine(target.getUniqueId()).location().toLocation().toCenterLocation());
                executor.sendMessage("§aTeleported to " + target.getName() + "'s mine.");
            }

            case "reset" -> {
                if (!isUser && !isAdmin) return deny(sender);
                OfflinePlayer target = getTarget(sender, args);
                if (target == null) return true;

                AutoReset.reset(target.getUniqueId());
                sender.sendMessage("§aMine has been reset for " + target.getName());
            }

            case "delete" -> {
                if (!isUser && !isAdmin) return deny(sender);
                OfflinePlayer target = getTarget(sender, args);
                if (target == null) return true;

                sender.sendMessage(Objects.requireNonNull(MineManager.delete(target.getUniqueId())));
            }

            case "create" -> {
                if (!isUser && !isAdmin) return deny(sender);
                OfflinePlayer target = getTarget(sender, args);
                if (target == null) return true;

                sender.sendMessage(MineManager.create(target.getUniqueId()));
            }

            case "expand" -> {
                if (!isAdmin) return deny(sender);
                if (args.length < 3) {
                    sender.sendMessage("§cUsage: /mine expand <player> <amount>");
                    return true;
                }

                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (!target.hasPlayedBefore()) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }

                int amount;
                try {
                    amount = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cAmount must be a number.");
                    return true;
                }

                sender.sendMessage(MineManager.expand(target.getUniqueId(), amount));
            }

            default -> sender.sendMessage("§cUnknown subcommand.");
        }

        return true;
    }

    private boolean deny(CommandSender sender) {
        sender.sendMessage("§cYou don't have permission to use this command.");
        return true;
    }

    private OfflinePlayer getTarget(CommandSender sender, String[] args) {
        if (args.length > 1) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (!target.hasPlayedBefore()) {
                sender.sendMessage("§cPlayer not found.");
                return null;
            }
            return target;
        }

        if (sender instanceof Player player) {
            return player;
        }

        sender.sendMessage("§cConsole must provide a player.");
        return null;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {

        boolean isAdmin = sender.hasPermission("mine.admin");
        boolean isUser = sender.hasPermission("mine.use");

        if (args.length == 1) {
            List<String> list = isAdmin ? ADMIN_COMMANDS : (isUser ? PLAYER_COMMANDS : Collections.emptyList());
            return list.stream().filter(cmd -> cmd.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }

        String sub = args[0].toLowerCase();

        if (args.length == 2) {
            if ((isAdmin && ADMIN_COMMANDS.contains(sub)) || (isUser && PLAYER_COMMANDS.contains(sub))) {
                if (List.of("create", "teleport", "reset", "delete", "expand").contains(sub)) {
                    return Bukkit.getOnlinePlayers().stream()
                            .map(Player::getName)
                            .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
        }

        if (args.length == 3 && sub.equals("expand") && isAdmin) {
            return Stream.of("1", "5", "10", "20")
                    .filter(a -> a.startsWith(args[2]))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
