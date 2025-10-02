package org.bnjrKemal.enchantments.Enchants;

import org.bnjrKemal.enchantments.ConfigManager;
import org.bnjrKemal.enchantments.Database;
import org.bnjrKemal.enchantments.Utils.Sell;
import org.bnjrKemal.enchantments.Utils.Upgrade;
import org.bnjrKemal.mineV2.MineV2;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

import static org.bnjrKemal.enchantments.Utils.Sell.sell;

public class JackHammer {

    private static final FileConfiguration config = ConfigManager.getConfig();
    public static final String PATH = "jackhammer";
    private static final int cooldown;
    private static final ChanceCalculator chanceCalculator;
    private static final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final Map<UUID, Boolean> jackHammerRunning = new HashMap<>();

    static {
        double minChance = config.getDouble(PATH + ".min-chance", 0.05);
        double maxChance = config.getDouble(PATH + ".max-chance", 0.5);
        int totalLevel = config.getInt(PATH + ".total-level", 1000);
        cooldown = config.getInt(PATH + ".cooldown", 30);

        chanceCalculator = new ChanceCalculator(minChance, maxChance, totalLevel);
    }

    public static void JackHammerEvent(UUID uuid, Location location) {
        if (!canUse(uuid)) return;
        int playerLevel = Database.getEnchantLevel(uuid, PATH);

        double chance = chanceCalculator.getChance(playerLevel);
        if (Math.random() >= chance) return;

        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        jackHammerRunning.put(uuid, true);

        int y = location.getBlockY();

        List<Sell.BlockData> blocksToBreak = MineV2.getLocations().get(uuid).stream()
                .filter(loc -> loc.getBlockY() == y && !loc.getBlock().getType().isAir())
                .map(loc -> new Sell.BlockData(loc, loc.getBlock().getType()))
                .toList();

        for (Sell.BlockData data : blocksToBreak)
            data.location().getBlock().setType(Material.AIR);

        sell(player, blocksToBreak);

        jackHammerRunning.put(uuid, false);
        startCooldown(uuid);
    }

    public static boolean isRunning(UUID uuid) {
        return jackHammerRunning.getOrDefault(uuid, false);
    }

    public static boolean canUse(UUID uuid) {
        long now = System.currentTimeMillis();
        if (!cooldowns.containsKey(uuid)) return true;

        long lastUsed = cooldowns.get(uuid);
        return (now - lastUsed) >= (cooldown * 1000L);
    }

    public static void startCooldown(UUID uuid) {
        cooldowns.put(uuid, System.currentTimeMillis());
    }

    /**
     * Upgrade işlemi artık Upgrade sınıfına devredildi.
     */
    public static boolean upgrade(UUID playerUUID, int currentLevel) {
        return Upgrade.upgrade(playerUUID, PATH, currentLevel);
    }

    public static double getChanceForLevel(int currentLevel) {
        return chanceCalculator.getChance(currentLevel);
    }

    public static class ChanceCalculator {
        private final double minChance;
        private final double maxChance;
        private final int totalLevel;

        public ChanceCalculator(double minChance, double maxChance, int totalLevel) {
            this.minChance = minChance;
            this.maxChance = maxChance;
            this.totalLevel = totalLevel;
        }

        public double getChance(int level) {
            int startLevel = config.getInt(PATH + ".start-level", 5);
            if (level < startLevel) return 0;
            if (level >= totalLevel) return maxChance;

            double levelsEffective = totalLevel - startLevel;
            double increasePerLevel = (maxChance - minChance) / levelsEffective;
            return minChance + (level - startLevel) * increasePerLevel;
        }
    }
}
