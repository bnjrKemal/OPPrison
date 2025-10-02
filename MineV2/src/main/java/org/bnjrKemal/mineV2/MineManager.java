package org.bnjrKemal.mineV2;

import com.sk89q.worldedit.math.BlockVector3;
import org.bnjrKemal.chunkV2.ChunkV2;
import org.bnjrKemal.mineV2.Events.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.UUID;

public class MineManager {

    public static String create(UUID uuid) {

        DatabaseManager database = MineV2.getInstance().getDatabaseManager();

        if (database.hasPlayerMine(uuid)) {
            return ConfigManager.getMessage("already-have-mine");
        }

        Location unClaimSpawn = database.getUnclaimedLocation();
        if (unClaimSpawn == null) {
            return ConfigManager.getMessage("no-unclaimed-mine-locations");
        }

        BlockVector3[] pos = RailUtils.getPoweredRailPositionsFromSchematic();
        if (pos == null || pos.length < 2) {
            return ConfigManager.getMessage("no-found-powered-rail");
        }

        Location pos1 = unClaimSpawn.clone().add(pos[0].x(), pos[0].y(), pos[0].z());
        Location pos2 = unClaimSpawn.clone().add(pos[1].x(), pos[1].y(), pos[1].z());

        DatabaseManager.PlayerMineData newMine = new DatabaseManager.PlayerMineData(
                uuid,
                new SerializableLocation(unClaimSpawn),
                new SerializableLocation(pos1),
                new SerializableLocation(pos2),
                0
        );

        database.setPlayerMine(uuid, newMine);

        AutoReset.reset(uuid);
        Utils.loadLocations(uuid);
        MineCreateEvent event = new MineCreateEvent(Bukkit.getPlayer(uuid));
        Bukkit.getPluginManager().callEvent(event);
        return ConfigManager.getMessage("mine-created");
    }

    public static String delete(UUID uuid) {
        DatabaseManager database = MineV2.getInstance().getDatabaseManager();

        if (!database.hasPlayerMine(uuid))
            return ConfigManager.getMessage("no-mine");

        ChunkV2.getAPI().paste(database.getPlayerMine(uuid).location().toLocation(), false);

        database.removePlayerMine(uuid);

        MineDeleteEvent event = new MineDeleteEvent(Bukkit.getPlayer(uuid), database.getPlayerMine(uuid));
        Bukkit.getPluginManager().callEvent(event);

        return ConfigManager.getMessage("mine-deleted");
    }

    public static String expand(UUID uuid, int amount) {
        DatabaseManager database = MineV2.getInstance().getDatabaseManager();
        if (!database.hasPlayerMine(uuid))
            return ConfigManager.getMessage("no-mine");

        int maxExpand = MineV2.getInstance().getConfig().getInt("max-expand", 12);

        DatabaseManager.PlayerMineData data = database.getPlayerMine(uuid);
        int currentExpand = data.expandLevel();
        int newExpand = currentExpand + amount;

        if (newExpand > maxExpand)
            return ConfigManager.getMessage("mine-expand-limit").replace("%limit%", String.valueOf(maxExpand));

        BlockVector3[] defPos = RailUtils.getPoweredRailPositionsFromSchematic();
        if (defPos == null || defPos.length < 2)
            return ConfigManager.getMessage("no-found-powered-rail");

        BlockVector3 def1 = defPos[0];
        BlockVector3 def2 = defPos[1];

        int defMinX = Math.min(def1.x(), def2.x());
        int defMaxX = Math.max(def1.x(), def2.x());
        int defMinY = Math.min(def1.y(), def2.y());
        int defMaxY = Math.max(def1.y(), def2.y());
        int defMinZ = Math.min(def1.z(), def2.z());
        int defMaxZ = Math.max(def1.z(), def2.z());

        int newMinX = defMinX - newExpand;
        int newMaxX = defMaxX + newExpand;
        int newMinZ = defMinZ - newExpand;
        int newMaxZ = defMaxZ + newExpand;

        int bedrockMinX = newMinX - 1;
        int bedrockMaxX = newMaxX + 1;
        int bedrockMinZ = newMinZ - 1;
        int bedrockMaxZ = newMaxZ + 1;

        Location center = data.location().toLocation();

        for (int x = bedrockMinX; x <= bedrockMaxX; x++) {
            for (int y = defMinY; y <= defMaxY; y++) {
                for (int z = bedrockMinZ; z <= bedrockMaxZ; z++) {
                    if (x >= newMinX && x <= newMaxX && z >= newMinZ && z <= newMaxZ) continue;

                    boolean isOnBorder = x == bedrockMinX || x == bedrockMaxX || z == bedrockMinZ || z == bedrockMaxZ || y == defMinY;
                    if (!isOnBorder) continue;

                    Location blockLoc = center.clone().add(x, y, z);
                    blockLoc.getBlock().setType(org.bukkit.Material.BEDROCK);
                }
            }
        }

        Location newPos1 = center.clone().add(newMinX, defMinY, newMinZ);
        Location newPos2 = center.clone().add(newMaxX, defMaxY, newMaxZ);

        database.setPlayerMine(uuid, new DatabaseManager.PlayerMineData(
                uuid,
                new SerializableLocation(center),
                new SerializableLocation(newPos1),
                new SerializableLocation(newPos2),
                newExpand
        ));

        AutoReset.reset(uuid);

        MineExpandEvent event = new MineExpandEvent(Bukkit.getPlayer(uuid), database.getPlayerMine(uuid));
        Bukkit.getPluginManager().callEvent(event);

        return ConfigManager.getMessage("mine-expanded")
                .replace("%amount%", String.valueOf(amount));
    }

}
