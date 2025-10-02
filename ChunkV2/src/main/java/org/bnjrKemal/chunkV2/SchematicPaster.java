package org.bnjrKemal.chunkV2;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;

public class SchematicPaster {

    /**
     * Pastes the given schematic clipboard at the given location.
     *
     * @param location  The Bukkit location where the schematic should be pasted.
     * @param clipboard The WorldEdit clipboard to paste.
     * @param ignoreAir Whether to ignore air blocks during pasting.
     * @param sender    Optional CommandSender for error reporting (can be null).
     */
    public static void paste(Location location, Clipboard clipboard, boolean ignoreAir, CommandSender sender) {
        try {
            World weWorld = BukkitAdapter.adapt(location.getWorld());
            BlockVector3 pastePos = BlockVector3.at(location.getBlockX(), location.getBlockY(), location.getBlockZ());

            try (EditSession session = WorldEdit.getInstance().newEditSession(weWorld)) {
                Operation operation = new ClipboardHolder(clipboard)
                        .createPaste(session)
                        .to(pastePos)
                        .ignoreAirBlocks(ignoreAir)
                        .build();
                Operations.complete(operation);
            }

        } catch (Exception e) {
            if (sender != null) {
                sender.sendMessage("§cPaste failed: " + e.getMessage());
            }
        }
    }
}

