package org.bnjrKemal.mineV2;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.function.pattern.RandomPattern;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import org.bnjrKemal.mineV2.Events.MineResetEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AutoReset {

    public static void reset(UUID uuid) {

        var data = MineV2.getInstance().getDatabaseManager().getPlayerMine(uuid);
        if (data == null) {
            System.out.println("[AutoReset] No mine found for UUID: " + uuid);
            return;
        }

        Location pos1 = data.pos1().toLocation();
        Location pos2 = data.pos2().toLocation();

        Map<Material, Double> blocks = getBlocks();

        World world = pos1.getWorld();
        if (world == null) {
            System.out.println("[AutoReset] World is null for pos1 location!");
            return;
        }

        BlockVector3 min = getVector(pos1, pos2, true);
        BlockVector3 max = getVector(pos1, pos2, false);

        CuboidRegion region = new CuboidRegion(min, max);

        RandomPattern pattern = new RandomPattern();
        blocks.forEach((material, chance) -> {
            var state = BukkitAdapter.adapt(material.createBlockData());
            pattern.add(state, chance);
        });

        Player player = Bukkit.getPlayer(uuid);
        MineResetEvent event = new MineResetEvent(player, data);
        Bukkit.getPluginManager().callEvent(event);
        if(event.isCancelled()) return;

        teleportToUp(uuid);

        try (EditSession session = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world))) {
            session.setBlocks(region, pattern);
        } catch (Exception ignored) {}
    }


    private static BlockVector3 getVector(Location l1, Location l2, boolean min) {
        int x = min ? Math.min(l1.getBlockX(), l2.getBlockX()) : Math.max(l1.getBlockX(), l2.getBlockX());
        int y = min ? Math.min(l1.getBlockY(), l2.getBlockY()) : Math.max(l1.getBlockY(), l2.getBlockY());
        int z = min ? Math.min(l1.getBlockZ(), l2.getBlockZ()) : Math.max(l1.getBlockZ(), l2.getBlockZ());
        return BlockVector3.at(x, y, z);
    }


    public static Map<Material, Double> getBlocks() {
        Map<Material, Double> result = new HashMap<>();
        var config = MineV2.getInstance().getConfigManager().getConfig();
        var section = config.getConfigurationSection("blocks");
        if (section == null) return result;

        for (String key : section.getKeys(false)) {
            Material mat = Material.getMaterial(key);
            if (mat != null) result.put(mat, config.getDouble("blocks." + key));
        }
        return result;
    }

    public static void teleportToUp(UUID uuid) {
        var data = MineV2.getInstance().getDatabaseManager().getPlayerMine(uuid);
        if (data == null) return;

        Location pos1 = data.pos1().toLocation();
        Location pos2 = data.pos2().toLocation();

        World world = pos1.getWorld();
        if (world == null) return;

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        for (Player player : world.getPlayers()) {
            Location loc = player.getLocation();
            if (loc.getX() >= minX && loc.getX() <= maxX &&
                    loc.getY() >= minY && loc.getY() <= maxY &&
                    loc.getZ() >= minZ && loc.getZ() <= maxZ) {

                Location teleportLoc = new Location(
                        world,
                        loc.getX(),
                        maxY + 1,
                        loc.getZ(),
                        loc.getYaw(),
                        loc.getPitch()
                );

                player.teleport(teleportLoc);
            }
        }
    }

}