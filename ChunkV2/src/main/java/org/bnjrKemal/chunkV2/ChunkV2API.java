package org.bnjrKemal.chunkV2;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;

import java.io.File;
import java.util.Set;

public class ChunkV2API {

    public World getPrisonWorld() {
        return WorldCreator.getWorld();
    }

    public Set<Location> getPastedLocations() {
        return PastedLocationStorage.load();
    }

    public int[] getSpiralCoordinates(int index) {
        return org.bnjrKemal.chunkV2.SpiralCoordinateGenerator.getSpiralCoordinates(index);
    }

    public File getSchematics(){
        return SchematicManager.getSchematic();
    }

    public void paste(Location location, boolean ignoreAir) {
        CommandSender sender = BPrisonV2.getInstance().getServer().getConsoleSender();
        Clipboard clipboard = PreregisterCommand.loadSchematic(sender);
        SchematicPaster.paste(location, clipboard, ignoreAir, sender);
    }

}
