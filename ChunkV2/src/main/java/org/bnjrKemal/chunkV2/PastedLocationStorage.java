package org.bnjrKemal.chunkV2;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

public class PastedLocationStorage {

    private static final File folder = new File(BPrisonV2.getInstance().getDataFolder(), ChunkV2.getInstance().getName());
    private static final File file = new File(folder, "chunks.json");
    private static final Gson gson = new Gson();

    static {
        if (!folder.exists() && !folder.mkdirs()) {
            BPrisonV2.getInstance().getLogger().warning("Could not create folder: " + folder.getAbsolutePath());
        }
    }

    public static void save(Set<Location> locations) {
        Set<SerializableLocation> serialized = locations.stream()
                .map(SerializableLocation::fromLocation)
                .collect(Collectors.toSet());

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(serialized, writer);
        } catch (IOException e) {
            BPrisonV2.getInstance().getLogger().warning("Failed to save chunks.json: " + e.getMessage());
        }
    }

    public static Set<Location> load() {
        if (!file.exists()) return new HashSet<>();

        try (FileReader reader = new FileReader(file)) {
            Type type = new TypeToken<Set<SerializableLocation>>() {}.getType();
            Set<SerializableLocation> deserialized = gson.fromJson(reader, type);
            return deserialized.stream()
                    .map(SerializableLocation::toLocation)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            BPrisonV2.getInstance().getLogger().warning("Failed to load chunks.json: " + e.getMessage());
            return new HashSet<>();
        }
    }

    private static class SerializableLocation {
        String world;
        double x, y, z;

        SerializableLocation(String world, double x, double y, double z) {
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        static SerializableLocation fromLocation(Location loc) {
            return new SerializableLocation(loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ());
        }

        Location toLocation() {
            World w = Bukkit.getWorld(world);
            return (w != null) ? new Location(w, x, y, z) : null;
        }
    }
}
