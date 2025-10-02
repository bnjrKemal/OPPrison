package org.bnjrKemal.earn;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class Earn extends JavaPlugin {

    static Earn instance;

    @Override
    public void onEnable() {
        instance = this;

        Bukkit.getPluginManager().registerEvents(new EarnListener(), this);

    }

    public static Earn getInstance() {
        return instance;
    }
}
