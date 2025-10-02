package org.bnjrKemal.enchantments;

import su.nightexpress.coinsengine.api.currency.Currency;

import java.util.*;

public class PlayerStats {

    private final List<Long> blockBreakTimestamps = new ArrayList<>();

    private final Map<Currency, List<EarningEvent>> currencyEarnings = new HashMap<>();

    private long totalBlocksBroken = 0;

    private final Map<Currency, Double> totalCurrencyEarned = new HashMap<>();

    public void recordBlockBreak(int second) {
        long now = System.currentTimeMillis();
        blockBreakTimestamps.add(now);
        totalBlocksBroken++;
        cleanupOldEvents(now, second);
    }

    public void recordCurrencyEarned(Currency currency, double amount, int second) {
        long now = System.currentTimeMillis();

        currencyEarnings.computeIfAbsent(currency, k -> new ArrayList<>())
                .add(new EarningEvent(now, amount));

        totalCurrencyEarned.put(currency,
                totalCurrencyEarned.getOrDefault(currency, 0.0) + amount);

        cleanupOldEvents(now, second);
    }

    private void cleanupOldEvents(long now, int second) {
        long cutoff = now - second * 1000L; // 60 saniye

        blockBreakTimestamps.removeIf(time -> time < cutoff);

        for (List<EarningEvent> list : currencyEarnings.values()) {
            list.removeIf(event -> event.timestamp < cutoff);
        }
    }

    public int getBlocksPerMinute() {
        return blockBreakTimestamps.size();
    }

    public double getCurrencyPerMinute(Currency currency) {
        List<EarningEvent> events = currencyEarnings.get(currency);
        if (events == null) return 0.0;
        return events.stream().mapToDouble(e -> e.amount).sum();
    }

    public long getTotalBlocksBroken() {
        return totalBlocksBroken;
    }

    public double getTotalCurrencyEarned(Currency currency) {
        return totalCurrencyEarned.getOrDefault(currency, 0.0);
    }

    private record EarningEvent(long timestamp, double amount) {}
}
