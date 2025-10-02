package org.bnjrKemal.enchantments.Utils;

import org.bnjrKemal.enchantments.PlayerStatsManager;
import org.bnjrKemal.mineBlocks.MineBlocksAPI;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;
import su.nightexpress.coinsengine.api.currency.Currency;

import java.util.List;
import java.util.Map;

public class Sell {

    public record BlockData(Location location, Material material) {}

    public static void sell(Player player, List<Sell.BlockData> blocks) {
        for (Sell.BlockData data : blocks) {
            Material material = data.material();
            Map<String, Double> prices = MineBlocksAPI.getValues().get(material);
            if (prices == null) continue;

            for (Map.Entry<String, Double> entry : prices.entrySet()) {
                Currency currency = CoinsEngineAPI.getCurrency(entry.getKey());
                Double price = entry.getValue();
                if (currency != null && price != null) {
                    CoinsEngineAPI.addBalance(player, currency, price);
                    PlayerStatsManager.recordBlockBreak(player.getUniqueId(), 60);
                    PlayerStatsManager.recordCurrencyEarned(player.getUniqueId(), currency, price, 60);
                }
            }
        }
    }

}
