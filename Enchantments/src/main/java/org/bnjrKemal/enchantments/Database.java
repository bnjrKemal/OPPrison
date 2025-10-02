package org.bnjrKemal.enchantments;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.bnjrKemal.bPrisonV2.BPrisonV2;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Database {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final Type typeToken = new TypeToken<Map<UUID, Map<String, Integer>>>() {}.getType();

    private static File dataFile;
    private static Map<UUID, Map<String, Integer>> database = new HashMap<>();

    static {
        init();
    }

    /**
     * Initializes the database file.
     */
    public static void init() {
        File addonFolder = new File(BPrisonV2.getInstance().getDataFolder(), Enchantments.getInstance().getName());

        if (!addonFolder.exists()) {
            boolean created = addonFolder.mkdirs();
            if (!created)
                BPrisonV2.getInstance().getLogger().warning("[EnchantmentAddon] Failed to create Enchantments folder!");
        }

        // plugins/BPrisonV2/Enchantments/database.json
        dataFile = new File(addonFolder, "database.json");

        if (!dataFile.exists()) {
            try {
                if (dataFile.createNewFile()) {
                    BPrisonV2.getInstance().getLogger().info("[EnchantmentAddon] Created database.json");
                    save();
                }
            } catch (IOException e) {
                BPrisonV2.getInstance().getLogger().severe("[EnchantmentAddon] Could not create database.json");
            }
        }

        load();
    }

    /**
     * Loads the database from file into memory.
     */
    public static void load() {
        if (!dataFile.exists()) return;

        try (FileReader reader = new FileReader(dataFile)) {
            Map<UUID, Map<String, Integer>> loaded = gson.fromJson(reader, typeToken);
            if (loaded != null) {
                database = loaded;
            }
        } catch (IOException ignored) {}
    }

    /**
     * Saves the database from memory to file.
     */
    public static void save() {
        try (FileWriter writer = new FileWriter(dataFile)) {
            gson.toJson(database, writer);
        } catch (IOException ignored) {}
    }

    /**
     * Get a player's enchantment levels.
     */
    public static Map<String, Integer> getPlayerEnchants(UUID playerUUID) {
        return database.computeIfAbsent(playerUUID, k -> new HashMap<>());
    }

    /**
     * Set a specific enchant level for a player.
     */
    public static void setEnchantLevel(UUID playerUUID, String enchant, int level) {
        database.computeIfAbsent(playerUUID, k -> new HashMap<>()).put(enchant, level);
        save();
    }

    /**
     * Get a specific enchant level for a player.
     */
    public static int getEnchantLevel(UUID playerUUID, String enchant) {
        return database.getOrDefault(playerUUID, new HashMap<>()).getOrDefault(enchant, 0);
    }

    /**
     * Remove all data for a player.
     */
    public static void removePlayer(UUID playerUUID) {
        database.remove(playerUUID);
        save();
    }

    /**
     * Clear entire database.
     */
    public static void clearAll() {
        database.clear();
        save();
    }
}
