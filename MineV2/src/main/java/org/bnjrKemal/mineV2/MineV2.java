package org.bnjrKemal.mineV2;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.*;

public final class MineV2 extends JavaPlugin {

    private static MineV2 instance;
    private DatabaseManager databaseManager;
    private ConfigManager configManager;
    private static MineV2API api;
    static Map<UUID, List<Location>> locations;

    public static Map<UUID, List<Location>> getLocations() {
        return locations;
    }

    @Override
    public void onEnable() {
        instance = this;
        locations = new HashMap<>();
        try {
            databaseManager = new DatabaseManager();
            databaseManager.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load the JSON database.", e);
        }
        Bukkit.getPluginManager().registerEvents(new MineListener(), this);
        configManager = new ConfigManager();
        configManager.init();
        var command = new MineV2Command();
        Objects.requireNonNull(getCommand("mine")).setExecutor(command);
        Objects.requireNonNull(getCommand("mine")).setTabCompleter(command);
        api = new MineV2API();

        Bukkit.getOnlinePlayers().forEach(player -> {
            UUID uuid = player.getUniqueId();
            Utils.loadLocations(uuid);
        });

    }

    public static MineV2 getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public static MineV2API getApi() {
        return api;
    }
}