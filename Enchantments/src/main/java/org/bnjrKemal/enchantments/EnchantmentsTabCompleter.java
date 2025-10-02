package org.bnjrKemal.enchantments;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class EnchantmentsTabCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String label,
                                                @NotNull String @NotNull [] args) {

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            List<String> subCommands = List.of("upgrade", "level", "add", "remove", "set", "refund");
            for (String sub : subCommands) {
                if (sub.startsWith(partial)) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase();

            if (sub.equals("upgrade") || sub.equals("level")) {
                String partial = args[1].toLowerCase();
                Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(partial))
                        .forEach(completions::add);
            } else if (sub.equals("add") || sub.equals("remove") || sub.equals("set") || sub.equals("refund")) {
                String partial = args[1].toLowerCase();
                Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(partial))
                        .forEach(completions::add);
            }
        } else if (args.length == 3) {
            String sub = args[0].toLowerCase();

            if (sub.equals("add") || sub.equals("remove") || sub.equals("set")) {
                Set<String> enchants = Objects.requireNonNull(ConfigManager.getConfig().getConfigurationSection("")).getKeys(false);
                String partial = args[2].toLowerCase();
                for (String enchant : enchants) {
                    if (enchant.toLowerCase().startsWith(partial)) {
                        completions.add(enchant);
                    }
                }
            }
        } else if (args.length == 4) {
            String sub = args[0].toLowerCase();

            if (sub.equals("add") || sub.equals("remove") || sub.equals("set")) {
                completions.add("1");
                completions.add("5");
                completions.add("10");
                completions.add("100");
            }
        }

        return completions;
    }
}
