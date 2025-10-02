package org.bnjrKemal.chunkV2;

import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ConfigManager {

    private static final File dataFolder = new File(
            BPrisonV2.getInstance().getDataFolder(),
            ChunkV2.getInstance().getName()
    );

    public static YamlConfiguration getConfig() {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            System.out.println("[ChunkV2] Failed to create folder: " + dataFolder.getAbsolutePath());
        }

        File configFile = new File(dataFolder, "config.yml");

        if (!configFile.exists()) {
            try (InputStream in = ChunkV2.getInstance().getClass().getClassLoader().getResourceAsStream("config.yml")) {
                if (in == null) {
                    System.out.println("[ChunkV2] config.yml not found in resources.");
                } else {
                    Files.copy(in, configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                System.out.println("[ChunkV2] Failed to copy config.yml: " + e.getMessage());
            }
        }

        return YamlConfiguration.loadConfiguration(configFile);
    }
}
