package org.bnjrKemal.mineV2;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bnjrKemal.chunkV2.ChunkV2;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DatabaseManager {

    private static final String JSON_FILE_NAME = "database.json";
    private static File jsonFile;
    private static final Gson gson = new Gson();
    private static Map<UUID, PlayerMineData> playerMines = new HashMap<>();

    public void load() throws IOException {
        jsonFile = new File(BPrisonV2.getInstance().getDataFolder(), MineV2.getInstance().getName() + File.separator + JSON_FILE_NAME);

        File parent = jsonFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create parent directories: " + parent.getAbsolutePath());
        }

        if (!jsonFile.exists() && !jsonFile.createNewFile()) {
            throw new IOException("Cannot create database.json file.");
        }

        try (Reader reader = new FileReader(jsonFile)) {
            Type type = new TypeToken<Map<UUID, PlayerMineData>>() {}.getType();
            Map<UUID, PlayerMineData> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                playerMines = loaded;
            }
        }
    }

    public void save() {
        try (Writer writer = new FileWriter(jsonFile)) {
            gson.toJson(playerMines, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save database.json", e);
        }
    }

    public PlayerMineData getPlayerMine(UUID uuid) {
        return playerMines.get(uuid);
    }

    public void setPlayerMine(UUID uuid, PlayerMineData data) {
        playerMines.put(uuid, data);
        save();
    }

    public boolean hasPlayerMine(UUID uuid) {
        return playerMines.containsKey(uuid);
    }

    public boolean hasLocationMine(Location location) {
        return playerMines.values().stream()
                .map(data -> data.location.toLocation())
                .anyMatch(loc -> loc.equals(location));
    }

    public void removePlayerMine(UUID uuid) {
        playerMines.remove(uuid);
        save();
    }

    public Location getUnclaimedLocation() {
        return ChunkV2.getAPI().getPastedLocations().stream()
                .filter(loc -> !hasLocationMine(loc))
                .findFirst()
                .orElse(null);
    }

    public record PlayerMineData(UUID uuid, SerializableLocation location, SerializableLocation pos1, SerializableLocation pos2, int expandLevel) {}
}
