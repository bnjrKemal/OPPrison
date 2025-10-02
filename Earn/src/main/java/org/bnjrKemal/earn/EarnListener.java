package org.bnjrKemal.earn;

import org.bnjrKemal.mineBlocks.MineBlocksAPI;
import org.bnjrKemal.mineV2.Events.MineBreakEvent;
import org.bnjrKemal.multiplier.MultiplierAPI;
import org.bnjrKemal.pickaxe.Pickaxe;
import org.bnjrKemal.pickaxe.PickaxeManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;

import java.util.Collection;
import java.util.Map;

public class EarnListener implements Listener {

    @EventHandler
    public void onBreak(MineBreakEvent e) {
        var block = e.getBlock();
        var player = e.getPlayer();

        Map<String, Double> value = MineBlocksAPI.getValues().get(block.getType());

        if (value == null || value.isEmpty())
           return;

        for (var entry : value.entrySet()) {
            String currency = entry.getKey();
            var cur = CoinsEngineAPI.getCurrency(currency);

            if (cur == null) continue;

            double earn = entry.getValue();

            // Pickaxe
            ItemStack heldItem = player.getInventory().getItemInMainHand();
            Collection<PickaxeManager.PickaxeData> pickaxeData = Pickaxe.getPickaxeManager().getAllPickaxes();

            for (var pickaxeEntry : pickaxeData) {
                if (pickaxeEntry.item().isSimilar(heldItem)) {

                    if (pickaxeEntry.currencies().containsKey(currency)) {
                        double pickaxeBonus = pickaxeEntry.currencies().get(currency);
                        earn *= pickaxeBonus;
                    }
                    break;
                }
            }

            // Multiplier
            double multiplier = MultiplierAPI.getMultiplier(player, currency);
            earn *= multiplier;

            // Final earn
            CoinsEngineAPI.addBalance(player, cur, earn);
        }
    }
}
