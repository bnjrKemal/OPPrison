package org.bnjrKemal.mineV2;

import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ConfigManager {

    private static File configFile;
    private static YamlConfiguration config;

    private static File messageFile;
    private static YamlConfiguration messages;
    private static String prefix;

    public void init() {
        File addonFolder = new File(BPrisonV2.getInstance().getDataFolder(), MineV2.getInstance().getName());

        if (!addonFolder.exists() && !addonFolder.mkdirs())
            BPrisonV2.getInstance().getLogger().warning("Failed to create folder: " + addonFolder.getAbsolutePath());

        configFile = new File(addonFolder, "config.yml");

        if (!configFile.exists()) {
            try (InputStream in = MineV2.class.getClassLoader().getResourceAsStream("config.yml")) {
                if (in != null) {
                    Files.copy(in, configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } else {
                    BPrisonV2.getInstance().getLogger().severe("config.yml not found in resources!");
                }
            } catch (IOException e) {
                BPrisonV2.getInstance().getLogger().severe("An error occurred while copying config.yml: " + e.getMessage());
            }
        }

        config = YamlConfiguration.loadConfiguration(configFile);

        String lang = config.getString("lang", "tr-TR");
        File messageFolder = new File(addonFolder, "messages");

        if (!messageFolder.exists() && !messageFolder.mkdirs()) {
            System.out.println("Failed to create messages folder: " + messageFolder.getAbsolutePath());
        }

        messageFile = new File(messageFolder, lang + ".yml");

        if (!messageFile.exists()) saveDefaultMessageFile(lang);

        messages = YamlConfiguration.loadConfiguration(messageFile);
        prefix = messages.getString("prefix", "§6[bPrison] §r");
    }

    private static void saveDefaultMessageFile(String lang) {
        String resourcePath = "messages/" + lang + ".yml";
        try (InputStream in = MineV2.getInstance().getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in != null) {
                Files.copy(in, messageFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                BPrisonV2.getInstance().getLogger().info("Default message file copied: " + resourcePath);
            } else {
                BPrisonV2.getInstance().getLogger().warning("Default message file not found: " + resourcePath);
            }
        } catch (IOException e) {
            BPrisonV2.getInstance().getLogger().severe("Failed to copy default message file: " + resourcePath + " - " + e.getMessage());
        }
    }

    public YamlConfiguration getConfig() {return config;}

    public void reload() {
        config = YamlConfiguration.loadConfiguration(configFile);
        messages = YamlConfiguration.loadConfiguration(messageFile);
        prefix = messages.getString("prefix", "§6[bPrison] §r");
    }

    public static String getMessage(String key) {
        String message = messages.getString("messages." + key, "Message not found: " + key);
        message = message.replace("%prefix%", prefix);
        return message;
    }

}
