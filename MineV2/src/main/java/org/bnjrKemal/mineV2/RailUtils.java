package org.bnjrKemal.mineV2;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bnjrKemal.chunkV2.ChunkV2;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RailUtils {
    public static BlockVector3[] getPoweredRailPositionsFromSchematic() {
        File schematicFile = ChunkV2.getAPI().getSchematics();

        if (schematicFile == null) {
            BPrisonV2.getInstance().getLogger().severe("[RailUtils] Schematic file is null!");
            return null;
        }

        if (!schematicFile.exists()) {
            BPrisonV2.getInstance().getLogger().severe("[RailUtils] Schematic file does not exist: " + schematicFile.getAbsolutePath());
            return null;
        }

        var format = ClipboardFormats.findByFile(schematicFile);
        if (format == null) {
            BPrisonV2.getInstance().getLogger().severe("[RailUtils] Unsupported schematic format for file: " + schematicFile.getName());
            return null;
        }

        try (ClipboardReader reader = format.getReader(new FileInputStream(schematicFile))) {
            Clipboard clipboard = reader.read();

            CuboidRegion region = new CuboidRegion(clipboard.getMinimumPoint(), clipboard.getMaximumPoint());

            List<Object> railPositions = new ArrayList<>();

            BlockVector3 reference = null;
            for (BlockVector3 vec : region) {
                if (clipboard.getBlock(vec).getBlockType() == BlockTypes.SEA_LANTERN) {
                    reference = vec;
                    break;
                }
            }

            assert reference != null;
            for (BlockVector3 vec : region) {
                var blockType = clipboard.getBlock(vec).getBlockType();
                if (blockType == BlockTypes.POWERED_RAIL) {
                    BlockVector3 clone = BlockVector3.at(vec.x(), vec.y() - 1, vec.z());
                    railPositions.add(clone.subtract(reference));

                    if (railPositions.size() >= 2) break;
                }
            }

            if (railPositions.size() == 2) {
                return new BlockVector3[]{(BlockVector3) railPositions.get(0), (BlockVector3) railPositions.get(1)};
            } else {
                BPrisonV2.getInstance().getLogger().warning("[RailUtils] Not enough POWERED_RAIL blocks found in schematic. Found: " + railPositions.size());
            }
        } catch (Exception e) {
            BPrisonV2.getInstance().getLogger().severe("[RailUtils] Error while reading schematic or searching powered rails: " + e.getMessage());
        }

        return null;
    }


}