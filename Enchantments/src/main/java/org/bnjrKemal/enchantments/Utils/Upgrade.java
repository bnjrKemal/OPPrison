package org.bnjrKemal.enchantments.Utils;

import org.bnjrKemal.enchantments.ConfigManager;
import org.bnjrKemal.enchantments.Database;
import org.bnjrKemal.enchantments.GUI.EnchantUtils;
import org.bnjrKemal.pickaxe.Pickaxe;
import org.bnjrKemal.pickaxe.PickaxeManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;
import su.nightexpress.coinsengine.api.currency.Currency;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Upgrade {

    private static final FileConfiguration config = ConfigManager.getConfig();

    /**
     * Genel upgrade metodu.
     * @param playerUUID Oyuncu UUID'si
     * @param enchantName Upgrade yapılacak enchant ismi (config'deki anahtar)
     * @param currentLevel Oyuncunun mevcut seviyesi
     * @return Başarı durumu
     */
    public static boolean upgrade(UUID playerUUID, String enchantName, int currentLevel) {
        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) return false;

        ConfigurationSection enchantSection = config.getConfigurationSection(enchantName);
        if (enchantSection == null) {
            player.sendMessage("§cEnchantment config not found for: " + enchantName);
            return false;
        }

        int totalLevel = EnchantUtils.getTotalLevel(enchantName);
        if (Database.getEnchantLevel(playerUUID, enchantName) >= totalLevel) {
            player.sendMessage("§cThis enchantment is already at its maximum level.");
            return false;
        }

        int startLevel = enchantSection.getInt("start-level", 5);
        double pickaxeLevel = CoinsEngineAPI.getBalance(player, Objects.requireNonNull(CoinsEngineAPI.getCurrency("pickaxeLevel")));
        if (pickaxeLevel < startLevel) {
            player.sendMessage("§cYou must reach pickaxe level " + startLevel + " to upgrade this enchant.");
            return false;
        }

        ConfigurationSection currenciesSection = enchantSection.getConfigurationSection("currencies");
        if (currenciesSection == null) {
            player.sendMessage("§cNo currencies defined for " + enchantName);
            return false;
        }

        Map<String, Double> prices = new HashMap<>();

        int nextLevel = currentLevel + 1;

        for (String currency : currenciesSection.getKeys(false)) {
            ConfigurationSection currencySection = currenciesSection.getConfigurationSection(currency);
            if (currencySection == null) continue;

            double initial = currencySection.getDouble("initial", 0);
            double increase = currencySection.getDouble("increase", 0);

            int effectiveLevel = nextLevel - startLevel;
            double price = initial + (effectiveLevel * increase);

            prices.put(currency, price);
        }

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            Currency currency = CoinsEngineAPI.getCurrency(entry.getKey());
            if (currency == null) {
                player.sendMessage("§cCurrency not found: " + entry.getKey());
                return false;
            }

            double price = entry.getValue();
            double balance = CoinsEngineAPI.getBalance(player, currency);
            if (balance < price) {
                player.sendMessage("§cNot enough " + entry.getKey() + " to upgrade " + enchantName + ". Required: " + price);
                return false;
            }
        }

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            Currency currency = CoinsEngineAPI.getCurrency(entry.getKey());
            assert currency != null;
            CoinsEngineAPI.removeBalance(player, currency, entry.getValue());
        }

        Database.setEnchantLevel(playerUUID, enchantName, nextLevel);
        player.sendMessage("§a" + enchantName + " upgraded to level " + nextLevel + "!");

        return true;
    }
}
