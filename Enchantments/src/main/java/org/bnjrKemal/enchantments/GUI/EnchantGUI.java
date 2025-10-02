package org.bnjrKemal.enchantments.GUI;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bnjrKemal.enchantments.ConfigManager;
import org.bnjrKemal.enchantments.Database;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EnchantGUI {

    private static final int MAIN_MENU_SIZE = 54;

    public static void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, MAIN_MENU_SIZE, Component.text("Enchantments"));

        for (String enchantName : EnchantUtils.getAllEnchantNames()) {
            ConfigurationSection guiSection = ConfigManager.getConfig().getConfigurationSection(enchantName + ".gui");
            if (guiSection == null) continue;

            String materialName = guiSection.getString("material", "STONE");
            Material material = Material.getMaterial(materialName.toUpperCase());
            if (material == null) material = Material.BARRIER;

            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();

            String displayName = guiSection.getString("name", "&e" + enchantName);
            int currentLevel = Database.getEnchantLevel(player.getUniqueId(), enchantName);
            int totalLevel = EnchantUtils.getTotalLevel(enchantName);
            double chance = EnchantUtils.getChanceForLevel(enchantName, currentLevel);

            List<String> finalLore = new ArrayList<>();

            for (String line : guiSection.getStringList("lore")) {
                if (line.contains("{currency-format}")) {
                    ConfigurationSection currenciesSection = ConfigManager.getConfig().getConfigurationSection(enchantName + ".currencies");
                    if (currenciesSection != null) {
                        for (String currencyKey : currenciesSection.getKeys(false)) {
                            double cost = EnchantUtils.getPrice(enchantName, currencyKey, currentLevel + 1);
                            String format = ConfigManager.getConfig().getString(enchantName + ".currency-format", "§a → %currency% » %price%");
                            format = format.replace("%currency%", currencyKey)
                                    .replace("%price%", String.format("%.2f", cost));
                            finalLore.add(format);
                        }
                    }
                } else {
                    line = line.replace("%level%", String.valueOf(currentLevel))
                            .replace("%total-level%", String.valueOf(totalLevel))
                            .replace("%chance%", String.format("%.2f", chance));
                    finalLore.add(line);
                }
            }

            meta.displayName(LegacyComponentSerializer.legacyAmpersand().deserialize(displayName));
            meta.lore(finalLore.stream()
                    .map(l -> LegacyComponentSerializer.legacyAmpersand().deserialize(l))
                    .collect(Collectors.toList()));

            if (guiSection.getBoolean("glow", false)) {
                meta.addEnchant(Enchantment.FORTUNE, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            item.setItemMeta(meta);

            int slot = guiSection.getInt("slot", -1);
            if (slot < 0 || slot >= MAIN_MENU_SIZE) {
                for (int i = 0; i < MAIN_MENU_SIZE; i++) {
                    if (inv.getItem(i) == null) {
                        slot = i;
                        break;
                    }
                }
            }

            inv.setItem(slot, item);
        }

        player.openInventory(inv);
    }
}
