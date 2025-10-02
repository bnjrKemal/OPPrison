package org.bnjrKemal.mineV2;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.bnjrKemal.mineV2.MineV2.getLocations;

public class Utils {

    public static void loadLocations(UUID uuid){
        DatabaseManager.PlayerMineData mine = MineV2.getApi().getInstance().getDatabaseManager().getPlayerMine(uuid);
        if (mine == null) return;

        Location pos1 = mine.pos1().toLocation();
        Location pos2 = mine.pos2().toLocation();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());

        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());

        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        List<Location> locations = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    locations.add(new Location(pos1.getWorld(), x, y, z));
                }
            }
        }

        getLocations().put(uuid, locations);
    }

}
