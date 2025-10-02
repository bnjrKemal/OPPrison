package org.bnjrKemal.enchantments;

import org.bnjrKemal.enchantments.GUI.EnchantGUIListener;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Enchantments extends JavaPlugin {

    private static Enchantments instance;

    @Override
    public void onEnable() {
        instance = this;

        Bukkit.getPluginManager().registerEvents(new EnchantmentListener(), this);
        Bukkit.getPluginManager().registerEvents(new EnchantGUIListener(), this);
        PluginCommand command = getCommand("enchantments");
        Objects.requireNonNull(command).setExecutor(new EnchantmentsCommand());
        Objects.requireNonNull(command).setTabCompleter(new EnchantmentsTabCompleter());
    }

    public static Enchantments getInstance() {
        return instance;
    }
}
