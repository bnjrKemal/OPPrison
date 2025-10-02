package org.bnjrKemal.enchantments;

import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;

public class ConfigManager {

    private static final File dataFolder = new File(
            BPrisonV2.getInstance().getDataFolder(),
            Enchantments.getInstance().getName()
    );

    private static File configFile;
    private static YamlConfiguration config;

    public static YamlConfiguration getConfig() {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            BPrisonV2.getInstance().getLogger().warning("[Earn] Failed to create folder: " + dataFolder.getAbsolutePath());
        }

        configFile = new File(dataFolder, "config.yml");

        if (!configFile.exists()) {
            try (InputStream in = Enchantments.getInstance().getClass().getClassLoader().getResourceAsStream("config.yml")) {
                if (in == null) {
                    BPrisonV2.getInstance().getLogger().severe("[Earn] config.yml not found in plugin resources!");
                } else {
                    Files.copy(in, configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    BPrisonV2.getInstance().getLogger().info("[Earn] Default config.yml copied to " + configFile.getAbsolutePath());
                }
            } catch (IOException e) {
                BPrisonV2.getInstance().getLogger().log(Level.SEVERE, "[Earn] Failed to copy default config.yml", e);
            }
        }

        config = YamlConfiguration.loadConfiguration(configFile);
        return config;
    }

    public static void saveConfig() {
        if (config != null && configFile != null) {
            try {
                config.save(configFile);
            } catch (IOException e) {
                BPrisonV2.getInstance().getLogger().log(Level.SEVERE, "[Earn] Failed to save config.yml", e);
            }
        }
    }

    public static void reloadConfig() {
        if (configFile != null) {
            config = YamlConfiguration.loadConfiguration(configFile);
        }
    }
}
