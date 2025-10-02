package org.bnjrKemal.enchantments;

import su.nightexpress.coinsengine.api.currency.Currency;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerStatsManager {

    private static final Map<UUID, PlayerStats> statsMap = new HashMap<>();

    public static PlayerStats getStats(UUID playerUUID) {
        return statsMap.computeIfAbsent(playerUUID, k -> new PlayerStats());
    }

    public static void recordBlockBreak(UUID playerUUID, int second) {
        getStats(playerUUID).recordBlockBreak(second);
    }

    public static void recordCurrencyEarned(UUID playerUUID, Currency currency, double amount, int second) {
        getStats(playerUUID).recordCurrencyEarned(currency, amount, second);
    }
}
