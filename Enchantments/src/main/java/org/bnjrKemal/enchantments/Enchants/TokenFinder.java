package org.bnjrKemal.enchantments.Enchants;

import org.bnjrKemal.enchantments.ConfigManager;
import org.bnjrKemal.enchantments.Database;
import org.bukkit.Bukkit;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TokenFinder {

    private static final TokenCalculator tokenCalculator;
    private static final String PATH = "tokenfinder";

    static {
        double maxChance = ConfigManager.getConfig().getDouble("token.chance.max", 0.99);
        int totalLevel = ConfigManager.getConfig().getInt("token.chance.total-level", 1000);
        int baseAmount = ConfigManager.getConfig().getInt("token.amount.base", 30);
        double multiplier = ConfigManager.getConfig().getDouble("token.amount.multiplier", 10.0);

        tokenCalculator = new TokenCalculator(maxChance, totalLevel, baseAmount, multiplier);
    }

    public static void TokenFinderEvent(UUID uuid){
        int level = Database.getEnchantLevel(uuid, PATH);

        if (tokenCalculator.shouldDropToken(level)) {
            int amount = tokenCalculator.calculateTokenAmount(level);
            Objects.requireNonNull(Bukkit.getPlayer(uuid)).sendMessage("§a+ " + amount + " Token");
            CoinsEngineAPI.addBalance(uuid, "token", amount);
        }
    }

    public static class TokenCalculator {

        private final int baseAmount;
        private final double amountMultiplier;

        private final double k;

        public TokenCalculator(double maxChance, int totalLevel, int baseAmount, double amountMultiplier) {
            this.baseAmount = baseAmount;
            this.amountMultiplier = amountMultiplier;

            this.k = Math.log(1 / (1 - maxChance)) / totalLevel;
        }

        public boolean shouldDropToken(int level) {
            double chance = 1 - Math.exp(-k * level);
            return Math.random() < chance;
        }

        public int calculateTokenAmount(int level) {
            int maxToken = (int) (baseAmount + level * amountMultiplier);
            return ThreadLocalRandom.current().nextInt(1, maxToken + 1);
        }
    }
}
