package org.bnjrKemal.enchantments;

import org.bnjrKemal.enchantments.Enchants.JackHammer;
import org.bnjrKemal.enchantments.Enchants.TokenFinder;
import org.bnjrKemal.mineV2.Events.MineBreakEvent;
import org.bnjrKemal.mineV2.Events.MineCreateEvent;
import org.bnjrKemal.pickaxe.Pickaxe;
import org.bnjrKemal.pickaxe.PickaxeManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import su.nightexpress.coinsengine.api.CoinsEngineAPI;


import java.util.Optional;
import java.util.UUID;

import static org.bnjrKemal.enchantments.Enchantments.*;

public class EnchantmentListener implements Listener {

    @EventHandler
    public void onMineBreak(MineBreakEvent e){
        Optional<PickaxeManager.PickaxeData> match = Pickaxe.getPickaxeManager().getAllPickaxes().stream()
                .filter(p -> p.item().isSimilar(e.getPlayer().getInventory().getItemInMainHand()))
                .findFirst();
        if (match.isEmpty()) return;

        UUID uuid = e.getPlayer().getUniqueId();

        if (!JackHammer.isRunning(uuid))
            JackHammer.JackHammerEvent(uuid, e.getBlock().getLocation());
        //TokenFinder.TokenFinderEvent(uuid);

    }
}
