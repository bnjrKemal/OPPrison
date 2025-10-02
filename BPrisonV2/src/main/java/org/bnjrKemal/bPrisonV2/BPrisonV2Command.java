package org.bnjrKemal.bPrisonV2;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.*;

import java.io.File;
import java.util.*;

public class BPrisonV2Command implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String @Nullable [] args
    ) {
        assert args != null;

        if (args.length == 0) {
            sender.sendMessage("§eBPrisonV2 Plugin - Commands: /bprison help");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help" -> {
                sender.sendMessage("§aAvailable commands:");
                sender.sendMessage("§7/bprison help");
                sender.sendMessage("§7/bprison reload");
                sender.sendMessage("§7/bprison info");
                sender.sendMessage("§7/bprison enable <jar>");
                sender.sendMessage("§7/bprison disable <pluginName>");
                sender.sendMessage("§7/bprison reload <pluginName>");
            }

            case "reload" -> {
                if (args.length == 1) {
                    sender.sendMessage("§6Reloading BPrisonV2 plugin... (example)");
                } else if (args.length == 2) {
                    String pluginName = args[1];
                    Plugin plugin = Bukkit.getPluginManager().getPlugin(pluginName);
                    if (plugin == null) {
                        sender.sendMessage("§cPlugin not found: " + pluginName);
                        return true;
                    }
                    Bukkit.getPluginManager().disablePlugin(plugin);
                    Bukkit.getPluginManager().enablePlugin(plugin);
                    sender.sendMessage("§aReloaded addon: " + pluginName);
                }
            }

            case "enable" -> {
                if (args.length != 2) {
                    sender.sendMessage("§cUsage: /bprison enable <jarFile>");
                    return true;
                }
                File jar = new File(BPrisonV2.getInstance().getAddonsFolder(), args[1]);
                if (!jar.exists()) {
                    sender.sendMessage("§cJar file not found: " + jar.getName());
                    return true;
                }
                try {
                    Plugin plugin = Bukkit.getPluginManager().getPlugin(jar.getPath());
                    assert plugin != null;
                    if(plugin.isEnabled()){
                        sender.sendMessage("§aAlready enabled addon: " + plugin.getName());
                        return true;
                    }
                    Bukkit.getPluginManager().loadPlugin(jar);
                    Bukkit.getPluginManager().enablePlugin(plugin);
                    sender.sendMessage("§aEnabled addon: " + plugin.getName());
                } catch (Exception e) {
                    sender.sendMessage("§cFailed to enable addon: " + jar.getName());
                }
            }

            case "disable" -> {
                if (args.length != 2) {
                    sender.sendMessage("§cUsage: /bprison disable <pluginName>");
                    return true;
                }
                Plugin plugin = Bukkit.getPluginManager().getPlugin(args[1]);
                if (plugin == null) {
                    sender.sendMessage("§cPlugin not found: " + args[1]);
                    return true;
                }
                Bukkit.getPluginManager().disablePlugin(plugin);
                sender.sendMessage("§aDisabled addon: " + plugin.getName());
            }

            case "info" -> sender.sendMessage("§bBPrisonV2 version 1.0 | Author: bnjrKemal");

            default -> sender.sendMessage("§cUnknown subcommand. Use /bprison help.");
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String @Nullable [] args
    ) {
        if (args.length == 1) {
            return Arrays.asList("help", "reload", "info", "enable", "disable");
        }

        if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "enable" -> {
                    File addonFolder = BPrisonV2.getInstance().getAddonsFolder();
                    if (addonFolder.exists() && addonFolder.isDirectory()) {
                        File[] jars = addonFolder.listFiles((dir, name) -> name.endsWith(".jar"));
                        if (jars != null) {
                            List<String> jarNames = new ArrayList<>();
                            for (File jar : jars) {
                                jarNames.add(jar.getName());
                            }
                            return jarNames;
                        }
                    }
                }

                case "disable", "reload" -> {
                    Plugin[] plugins = Bukkit.getPluginManager().getPlugins();
                    List<String> pluginNames = new ArrayList<>();
                    for (Plugin plugin : plugins) {
                        pluginNames.add(plugin.getName());
                    }
                    return pluginNames;
                }
            }
        }

        return Collections.emptyList();
    }
}
