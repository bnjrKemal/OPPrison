package org.bnjrKemal.pickaxe;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

public class PickaxeListener implements Listener {

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if(!Pickaxe.getInstance().getCustomConfig().getBoolean("dropPickaxe")) return;
        ItemStack dropped = e.getItemDrop().getItemStack();

        for (PickaxeManager.PickaxeData data : Pickaxe.getPickaxeManager().getAllPickaxes()) {
            if (data.item().isSimilar(dropped)) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if(!Pickaxe.getInstance().getCustomConfig().getBoolean("dropPickaxe")) return;
        e.getDrops().removeIf(item -> {
            for (PickaxeManager.PickaxeData data : Pickaxe.getPickaxeManager().getAllPickaxes()) {
                if (data.item().isSimilar(item)) {
                    return true;
                }
            }
            return false;
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if(!Pickaxe.getInstance().getCustomConfig().getBoolean("giveOnJoin")) return;
        Player player = e.getPlayer();

        giveEffect(e.getPlayer(), e.getPlayer().getInventory().getItemInMainHand());

        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null) continue;

            for (PickaxeManager.PickaxeData data : Pickaxe.getPickaxeManager().getAllPickaxes()) {
                if (data.item().isSimilar(item))
                    player.getInventory().setItem(i, data.item().clone());
            }
        }
    }

    @EventHandler
    public void onSlotChange(PlayerItemHeldEvent e) {
        giveEffect(e.getPlayer(), e.getPlayer().getInventory().getItem(e.getNewSlot()));
    }

    private void giveEffect(@NotNull Player player, ItemStack newItem) {

        boolean newIsPickaxe = false;

        for (PickaxeManager.PickaxeData data : Pickaxe.getPickaxeManager().getAllPickaxes()) {
            if (newItem != null && data.item().isSimilar(newItem)) {
                newIsPickaxe = true;

                player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, Integer.MAX_VALUE, 1, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
                break;
            }
        }

        if (!newIsPickaxe) {
            player.removePotionEffect(PotionEffectType.HASTE);
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
    }
}
