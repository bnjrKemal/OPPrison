package org.bnjrKemal.chunkV2;

import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.generator.ChunkGenerator;

import java.util.*;

public class WorldCreator {

    private static final String WORLD_NAME = "bPrisonWorld";
    private static World world = Bukkit.getWorld(WORLD_NAME);

    public static void loadEmptyWorld() {
        if (world == null) {
            world = new org.bukkit.WorldCreator(WORLD_NAME)
                    .type(WorldType.NORMAL)
                    .generator(new EmptyChunkGenerator())
                    .generateStructures(false)
                    .createWorld();

            if (world == null) {
                BPrisonV2.getInstance().getLogger().severe("[bPrison] Failed to create world: " + WORLD_NAME);
                return;
            }

            BPrisonV2.getInstance().getLogger().info("[bPrison] World loaded: " + world.getName());
        }

        applyGameRules(world, getConfiguredGameRules());
    }

    private static void applyGameRules(World world, Map<GameRule<?>, Object> rules) {
        rules.forEach((rule, value) -> {
            try {
                @SuppressWarnings("unchecked")
                GameRule<Object> castRule = (GameRule<Object>) rule;
                if (value instanceof Boolean || value instanceof Integer) {
                    world.setGameRule(castRule, value);
                } else {
                    BPrisonV2.getInstance().getLogger().warning("[bPrison] Unsupported GameRule type: " + rule.getName());
                }
            } catch (Exception e) {
                BPrisonV2.getInstance().getLogger().warning("[bPrison] Failed to set GameRule: " + rule.getName());
            }
        });
    }

    public static World getWorld() {
        return world;
    }

    private static Map<GameRule<?>, Object> getConfiguredGameRules() {
        Map<GameRule<?>, Object> result = new HashMap<>();
        YamlConfiguration config = ConfigManager.getConfig();

        if (!config.contains("gameRules")) return result;

        Objects.requireNonNull(config.getConfigurationSection("gameRules")).getKeys(false).forEach(key -> {
            GameRule<?> rule = GameRule.getByName(key);
            if (rule != null) {
                result.put(rule, config.get("gameRules." + key));
            }
        });

        return result;
    }

    public static class EmptyChunkGenerator extends ChunkGenerator {}
}