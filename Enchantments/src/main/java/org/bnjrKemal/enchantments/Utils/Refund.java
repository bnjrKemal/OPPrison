package org.bnjrKemal.enchantments.Utils;

import org.bnjrKemal.enchantments.Database;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;
import su.nightexpress.coinsengine.api.currency.Currency;

import java.util.Map;
import java.util.UUID;

public class Refund {

    public static boolean refund(UUID playerUUID, String enchantName) {
        int currentLevel = Database.getEnchantLevel(playerUUID, enchantName);

        if (currentLevel <= 0)
            return false;

        var config = org.bnjrKemal.enchantments.ConfigManager.getConfig();

        if (!config.getBoolean(enchantName + ".refund.enabled", false))
            return false;

        double refundPercentage = config.getDouble(enchantName + ".refund.percentage", 50.0) / 100.0;

        Map<String, Double> pricesToRefund = calculateTotalRefundPrices(currentLevel, refundPercentage, enchantName);

        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) return false;

        for (Map.Entry<String, Double> entry : pricesToRefund.entrySet()) {
            Currency currency = CoinsEngineAPI.getCurrency(entry.getKey());
            if (currency == null) {
                player.sendMessage("§cCurrency not found: " + entry.getKey());
                continue;
            }
            double refundAmount = entry.getValue();
            if (refundAmount > 0) {
                CoinsEngineAPI.addBalance(player, currency, refundAmount);
            }
        }

        Database.setEnchantLevel(playerUUID, enchantName, currentLevel - 1);

        return true;
    }

    private static Map<String, Double> calculateTotalRefundPrices(int currentLevel, double refundPercentage, String enchantName) {
        var config = org.bnjrKemal.enchantments.ConfigManager.getConfig();
        var currenciesSection = config.getConfigurationSection(enchantName + ".currencies");

        Map<String, Double> totalRefunds = new java.util.HashMap<>();
        if (currenciesSection == null) return totalRefunds;

        int startLevel = config.getInt(enchantName + ".start-level", 5);

        for (String currencyName : currenciesSection.getKeys(false)) {
            var currencySection = currenciesSection.getConfigurationSection(currencyName);
            if (currencySection == null) continue;

            double initial = currencySection.getDouble("initial", 0);
            double increase = currencySection.getDouble("increase", 0);

            double totalSpent = 0;

            for (int lvl = startLevel; lvl < currentLevel; lvl++) {
                int effectiveLvl = lvl - startLevel;
                double price = initial + (effectiveLvl * increase);
                totalSpent += price;
            }

            totalRefunds.put(currencyName, totalSpent * refundPercentage);
        }

        return totalRefunds;
    }
}

