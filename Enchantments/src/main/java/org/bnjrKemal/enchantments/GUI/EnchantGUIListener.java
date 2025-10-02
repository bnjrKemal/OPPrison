package org.bnjrKemal.enchantments.GUI;

import org.bnjrKemal.enchantments.Database;
import org.bnjrKemal.enchantments.Enchantments;
import org.bnjrKemal.enchantments.Utils.Refund;
import org.bnjrKemal.enchantments.Utils.Upgrade;
import org.bnjrKemal.pickaxe.Pickaxe;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Objects;

public class EnchantGUIListener implements Listener {

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT_CLICK")) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) return;

        boolean matches = Pickaxe.getPickaxeManager().getAllPickaxes().stream()
                .anyMatch(pickaxeData -> pickaxeData.item().isSimilar(item));

        if (!matches) return;
        event.setCancelled(true);

        EnchantGUI.openMainMenu(player);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        Player player = (Player) event.getWhoClicked();

        String title = LegacyComponentSerializer.legacySection().serialize(event.getView().title()).toLowerCase();

        if (!title.equals("enchantments")) return;

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (!clicked.hasItemMeta() || clicked.getItemMeta().displayName() == null) return;

        String clickedName = LegacyComponentSerializer.legacyAmpersand()
                .serialize(Objects.requireNonNull(clicked.getItemMeta().displayName()))
                .toLowerCase();

        for (String enchantName : EnchantUtils.getAllEnchantNames()) {
            if (!clickedName.contains(enchantName)) continue;
            if (event.getClick().equals(ClickType.SHIFT_LEFT)) {
                boolean refund = Refund.refund(player.getUniqueId(), enchantName);
                if(!refund){
                    player.sendMessage(Component.text("§c" + enchantName + " cannot refunded!"));
                } else {
                    player.sendMessage(Component.text("§a" + enchantName + " refunded!"));
                    Bukkit.getScheduler().runTaskLater(Enchantments.getInstance(), () -> {
                        EnchantGUI.openMainMenu(player);
                    }, 5L);
                }
            }
            else if (event.getClick().equals(ClickType.SHIFT_RIGHT)) {
                int currentLevel = Database.getEnchantLevel(player.getUniqueId(), enchantName);
                Upgrade.upgrade(player.getUniqueId(), enchantName, currentLevel);
                Bukkit.getScheduler().runTaskLater(Enchantments.getInstance(), () -> EnchantGUI.openMainMenu(player), 5L);
            }
        }
    }
}
