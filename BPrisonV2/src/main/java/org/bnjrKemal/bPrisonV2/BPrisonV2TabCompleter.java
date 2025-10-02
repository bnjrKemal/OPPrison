package org.bnjrKemal.bPrisonV2;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class BPrisonV2TabCompleter implements TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("help", "reload", "info", "enable", "disable");

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String @Nullable [] args
    ) {
        assert args != null;
        if (args.length == 1) {
            return SUBCOMMANDS.stream()
                    .filter(sub -> sub.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && Arrays.asList("enable", "disable", "reload").contains(args[0].toLowerCase())) {
            File addonsFolder = BPrisonV2.getInstance().getAddonsFolder();
            File[] jarFiles = addonsFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));

            if (jarFiles == null) return Collections.emptyList();

            return Arrays.stream(jarFiles)
                    .map(File::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
