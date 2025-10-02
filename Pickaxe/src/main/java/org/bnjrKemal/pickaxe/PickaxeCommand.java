package org.bnjrKemal.pickaxe;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class PickaxeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String @NotNull [] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage("§cUsage: /pickaxe <set|give|level> ...");
            return true;
        }

        FileConfiguration config = Pickaxe.getInstance().getCustomConfig();

        String sub = args[0].toLowerCase();

        switch (sub) {
            // -------------------- PICKAXE SET --------------------
            case "set" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /pickaxe set <name> <currency>:<amount> ...");
                    return true;
                }

                ItemStack item = player.getInventory().getItemInMainHand();
                if (item.getType().isAir()) {
                    player.sendMessage("§cYou must hold a pickaxe in your main hand.");
                    return true;
                }

                var meta = item.getItemMeta();
                if (meta != null) {
                    meta.setUnbreakable(true);
                    item.setItemMeta(meta);
                }

                String name = args[1].toLowerCase();

                Map<String, Double> currencyMap = new HashMap<>();
                for (int i = 2; i < args.length; i++) {
                    String[] split = args[i].split(":");
                    if (split.length != 2) continue;

                    String currency = split[0].toLowerCase();
                    try {
                        double amount = Double.parseDouble(split[1]);
                        currencyMap.put(currency, amount);
                    } catch (NumberFormatException ignored) {
                        player.sendMessage("§cInvalid number: " + split[1]);
                    }
                }

                String path = "pickaxes." + name;
                config.set(path + ".item", item);
                for (Map.Entry<String, Double> entry : currencyMap.entrySet())
                    config.set(path + "." + entry.getKey(), entry.getValue());

                Pickaxe.getInstance().saveCustomConfigFile();
                Pickaxe.getPickaxeManager().loadPickaxes();
                player.sendMessage("§aSaved pickaxe: " + name);
                return true;

                // -------------------- PICKAXE GIVE --------------------
            }
            case "give" -> {
                if (args.length < 2) {
                    player.sendMessage("§cUsage: /pickaxe give <name>");
                    return true;
                }

                String name = args[1].toLowerCase();
                ConfigurationSection section = config.getConfigurationSection("pickaxes." + name);
                if (section == null || !section.isSet("item")) {
                    player.sendMessage("§cPickaxe not found: " + name);
                    return true;
                }

                ItemStack item = config.getItemStack("pickaxes." + name + ".item");
                if (item != null) {
                    player.getInventory().addItem(item);
                    player.sendMessage("§aGiven pickaxe: " + name);
                } else {
                    player.sendMessage("§cFailed to load item.");
                }
                return true;
            }
        }

        player.sendMessage("§cUnknown subcommand.");
        return true;
    }
}
