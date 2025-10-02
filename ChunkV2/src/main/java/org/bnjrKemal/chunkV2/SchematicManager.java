package org.bnjrKemal.chunkV2;

import org.bnjrKemal.bPrisonV2.BPrisonV2;

import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class SchematicManager {

    private static final File SCHEMATICS_FOLDER = new File(
            BPrisonV2.getInstance().getDataFolder(),
            ChunkV2.getInstance().getName() + File.separator + "schematics"
    );

    public static File getSchematic() {
        if (!initFolder()) return null;

        String schematicName = ConfigManager.getConfig().getString("schematic", "firstmine.schem");
        File schematicFile = new File(SCHEMATICS_FOLDER, schematicName);

        if (!schematicFile.exists()) {
            BPrisonV2.getInstance().getLogger().severe("Schematic not found: " + schematicFile.getAbsolutePath());
            return null;
        }

        return schematicFile;
    }

    private static boolean initFolder() {
        if (!SCHEMATICS_FOLDER.exists() && !SCHEMATICS_FOLDER.mkdirs()) {
            BPrisonV2.getInstance().getLogger().severe("Failed to create folder: " + SCHEMATICS_FOLDER.getAbsolutePath());
            return false;
        }

        if (Objects.requireNonNull(SCHEMATICS_FOLDER.listFiles()).length == 0) {
            File defaultFile = new File(SCHEMATICS_FOLDER, "firstmine.schem");
            copyDefaultSchematic(defaultFile);
        }

        return true;
    }

    private static void copyDefaultSchematic(File targetFile) {
        try (InputStream in = ChunkV2.getInstance().getClass().getResourceAsStream("/schematics/firstmine.schem")) {
            if (in == null) {
                BPrisonV2.getInstance().getLogger().warning("Default schematic not found in JAR: /schematics/firstmine.schem");
                return;
            }
            Files.copy(in, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            BPrisonV2.getInstance().getLogger().info("Copied default schematic: " + targetFile.getName());
        } catch (IOException e) {
            BPrisonV2.getInstance().getLogger().severe("Failed to copy default schematic: " + e.getMessage());
        }
    }
}
