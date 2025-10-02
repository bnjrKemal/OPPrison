package org.bnjrKemal.pickaxe;

import net.kyori.adventure.audience.Audience;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

public final class Pickaxe extends JavaPlugin {

    private static PickaxeManager pickaxeManager;
    private FileConfiguration pickaxeConfig;
    private static Pickaxe instance;
    private File pickaxeFile;

    @Override
    public void onEnable() {
        instance = this;
        saveCustomConfig();
        Objects.requireNonNull(getCommand("pickaxe")).setExecutor(new PickaxeCommand());
        Objects.requireNonNull(getCommand("pickaxe")).setTabCompleter(new PickaxeTabCompleter());
        pickaxeManager = new PickaxeManager();
        pickaxeManager.loadPickaxes();
        getServer().getPluginManager().registerEvents(new PickaxeListener(), this);

    }

    public void saveCustomConfig() {
        pickaxeFile = new File(BPrisonV2.getInstance().getDataFolder() + File.separator + this.getName(), "pickaxes.yml");
        if (!pickaxeFile.exists()) saveResource("pickaxes.yml", false);
        pickaxeConfig = YamlConfiguration.loadConfiguration(pickaxeFile);
    }

    public FileConfiguration getCustomConfig() {
        if (pickaxeConfig == null) {
            saveCustomConfig();
        }
        return pickaxeConfig;
    }

    public void saveCustomConfigFile() {
        try {
            getCustomConfig().save(pickaxeFile);
        } catch (IOException ignored) {}
    }


    public static Pickaxe getInstance() {
        return instance;
    }

    public static PickaxeManager getPickaxeManager() {
        return pickaxeManager;
    }
}
