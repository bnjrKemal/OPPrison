package org.bnjrKemal.enchantments.GUI;

import org.bnjrKemal.enchantments.ConfigManager;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Map;
import java.util.Set;

public class EnchantUtils {

    private static final ConfigurationSection config = ConfigManager.getConfig();

    public static Set<String> getAllEnchantNames() {
        return config.getKeys(false);
    }

    public static int getGuiSlot(String enchantName) {
        return config.getInt(enchantName + ".gui.slot", 10);
    }

    public static int getTotalLevel(String enchantName) {
        return config.getInt(enchantName + ".total-level", 1000);
    }

    public static double getMinChance(String enchantName) {
        return config.getDouble(enchantName + ".min-chance", 0.0);
    }

    public static double getMaxChance(String enchantName) {
        return config.getDouble(enchantName + ".max-chance", 100.0);
    }

    public static int getStartLevel(String enchantName) {
        return config.getInt(enchantName + ".start-level", 1);
    }

    public static Map<String, Object> getCurrencies(String enchantName) {
        ConfigurationSection section = config.getConfigurationSection(enchantName + ".currencies");
        return section == null ? Map.of() : section.getValues(false);
    }

    public static double getChanceForLevel(String enchantName, int level) {
        int totalLevel = getTotalLevel(enchantName);
        double minChance = getMinChance(enchantName);
        double maxChance = getMaxChance(enchantName);

        if (level <= 0) return minChance;
        if (level >= totalLevel) return maxChance;

        double range = maxChance - minChance;
        double progress = (double) level / totalLevel;

        return minChance + (range * progress);
    }

    public static double getPrice(String enchantName, String currencyName, int level) {
        int startLevel = getStartLevel(enchantName);
        if (level < startLevel) return 0;

        ConfigurationSection currencySection = ConfigManager.getConfig().getConfigurationSection(enchantName + ".currencies." + currencyName);
        if (currencySection == null) return 0;

        double initial = currencySection.getDouble("initial", 0);
        double increase = currencySection.getDouble("increase", 0);

        int effectiveLevel = level - startLevel;
        return initial + effectiveLevel * increase;
    }
}
