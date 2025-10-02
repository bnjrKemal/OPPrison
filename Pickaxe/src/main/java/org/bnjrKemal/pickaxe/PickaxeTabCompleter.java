package org.bnjrKemal.pickaxe;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class PickaxeTabCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("set");
            completions.add("give");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            Set<String> names = Pickaxe.getInstance().getCustomConfig()
                    .getConfigurationSection("pickaxes") != null
                    ? Objects.requireNonNull(Pickaxe.getInstance().getCustomConfig().getConfigurationSection("pickaxes")).getKeys(false)
                    : Set.of();

            completions.addAll(names);
        }

        return completions;
    }
}
