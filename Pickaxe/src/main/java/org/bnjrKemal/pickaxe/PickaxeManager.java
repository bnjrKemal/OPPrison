package org.bnjrKemal.pickaxe;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class PickaxeManager {

    private final Map<String, PickaxeData> pickaxes = new HashMap<>();

    public void loadPickaxes() {
        pickaxes.clear();

        FileConfiguration config = Pickaxe.getInstance().getCustomConfig();
        ConfigurationSection section = config.getConfigurationSection("pickaxes");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection pickaxeSection = section.getConfigurationSection(key);
            if (pickaxeSection == null) continue;

            ItemStack item = pickaxeSection.getItemStack("item");
            if (item == null) continue;

            Map<String, Double> currencies = new HashMap<>();
            for (String currencyKey : pickaxeSection.getKeys(false)) {
                if (currencyKey.equals("item")) continue;
                currencies.put(currencyKey, pickaxeSection.getDouble(currencyKey));
            }

            PickaxeData data = new PickaxeData(key, item, currencies);
            pickaxes.put(key.toLowerCase(), data);
        }
    }

    public Collection<PickaxeData> getAllPickaxes() {
        return pickaxes.values();
    }

    public record PickaxeData(String id, ItemStack item, Map<String, Double> currencies) {}
}
