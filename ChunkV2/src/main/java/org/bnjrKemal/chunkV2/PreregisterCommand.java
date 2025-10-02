package org.bnjrKemal.chunkV2;

import com.sk89q.worldedit.*;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.*;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.operation.*;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.*;

public class PreregisterCommand {

    private static boolean isRunning = false;

    public static void execute(@NotNull CommandSender sender, @NotNull String[] args) {
        if (isRunning) {
            sender.sendMessage("§cPre-regeneration is already in progress!");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUsage: /bprison chunk preregen <amount>");
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            sender.sendMessage("§cInvalid amount! Must be a positive integer.");
            return;
        }

        int nextIndex = getNextAvailableIndex();
        BPrisonV2.getInstance().getServer().setWhitelist(true);
        isRunning = true;

        Set<Location> pastedLocations = PastedLocationStorage.load();
        int distance = ConfigManager.getConfig().getInt("distanceBetween");
        int height = ConfigManager.getConfig().getInt("height");

        Clipboard clipboard = loadSchematic(sender);
        if (clipboard == null) {
            isRunning = false;
            BPrisonV2.getInstance().getServer().setWhitelist(false);
            return;
        }

        org.bukkit.World world = WorldCreator.getWorld();

        new BukkitRunnable() {
            int index = nextIndex;
            int placed = 0;

            @Override
            public void run() {
                if (placed >= amount) {
                    BPrisonV2.getInstance().getServer().setWhitelist(false);
                    isRunning = false;
                    sender.sendMessage("§aPre-regeneration finished.");
                    PastedLocationStorage.save(pastedLocations);
                    cancel();
                    return;
                }

                int[] coord = SpiralCoordinateGenerator.getSpiralCoordinates(index);
                Location loc = new Location(world, coord[0] * distance, height, coord[1] * distance);

                if (pastedLocations.contains(loc)) {
                    index++;
                    return;
                }

                try {
                    World weWorld = BukkitAdapter.adapt(world);
                    BlockVector3 pastePos = BlockVector3.at(loc.getX(), loc.getY(), loc.getZ());

                    try (EditSession session = WorldEdit.getInstance().newEditSession(weWorld)) {
                        Operation operation = new ClipboardHolder(clipboard)
                                .createPaste(session)
                                .to(pastePos)
                                .ignoreAirBlocks(true)
                                .build();
                        Operations.complete(operation);
                    }

                    pastedLocations.add(loc);
                    sender.sendMessage("§aPasted at: " + loc.getBlockX() + ", " + height + ", " + loc.getBlockZ());
                    BPrisonV2.getInstance().getLogger().info("[bPrison] Pasted at " + loc);

                    placed++;
                } catch (Exception e) {
                    sender.sendMessage("§cPaste failed: " + e.getMessage());
                }

                index++;
            }
        }.runTaskTimer(BPrisonV2.getInstance(), 0L, 20L * 7);
    }

    public static Clipboard loadSchematic(CommandSender sender) {
        File schematic = SchematicManager.getSchematic();
        if (schematic == null) {
            sender.sendMessage("§cSchematic file not found!");
            return null;
        }

        try (FileInputStream fis = new FileInputStream(schematic)) {
            ClipboardFormat format = ClipboardFormats.findByFile(schematic);
            if (format == null) {
                sender.sendMessage("§cUnsupported schematic format!");
                return null;
            }
            return format.getReader(fis).read();
        } catch (IOException e) {
            sender.sendMessage("§cError reading schematic: " + e.getMessage());
            return null;
        }
    }

    private static int getNextAvailableIndex() {
        Set<Location> pasted = PastedLocationStorage.load();
        org.bukkit.World world = WorldCreator.getWorld();
        int distance = ConfigManager.getConfig().getInt("distanceBetween");
        int height = ConfigManager.getConfig().getInt("height");

        for (int i = 0; ; i++) {
            int[] coordinates = SpiralCoordinateGenerator.getSpiralCoordinates(i);
            Location loc = new Location(world, coordinates[0] * distance, height, coordinates[1] * distance);
            if (!pasted.contains(loc)) return i;
        }
    }
}
