package org.bnjrKemal.chunkV2;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class ChunkV2 extends JavaPlugin {

    private static ChunkV2 instance;
    private static ChunkV2API api;

    @Override
    public void onEnable() {
        instance = this;
        WorldCreator.loadEmptyWorld();
        ChunkV2Command command = new ChunkV2Command();
        Objects.requireNonNull(getCommand("chunkv2")).setExecutor(command);
        Objects.requireNonNull(getCommand("chunkv2")).setTabCompleter(command);
        api = new ChunkV2API();
    }

    public static ChunkV2 getInstance() {
        return instance;
    }

    public static ChunkV2API getAPI() {
        return api;
    }

}
