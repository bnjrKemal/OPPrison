package org.bnjrKemal.chunkV2;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChunkV2Command implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            sender.sendMessage("§cUsage: /bprison chunk preregen <amount>");
            return true;
        }

        if (args[0].equalsIgnoreCase("preregen")) PreregisterCommand.execute(sender, args);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            return List.of("preregen");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("preregen")) {
            return List.of("100", "150", "250", "350");
        }
        return List.of();
    }
}
