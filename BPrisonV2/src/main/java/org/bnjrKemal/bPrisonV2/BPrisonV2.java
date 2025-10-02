package org.bnjrKemal.bPrisonV2;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;

public final class BPrisonV2 extends JavaPlugin {

    private static BPrisonV2 instance;
    private File addonsFolder;

    @Override
    public void onEnable() {
        instance = this;

        addonsFolder = new File(getDataFolder(), "addons");
        if (!addonsFolder.exists() && addonsFolder.mkdirs())
            getLogger().info("Addons folder created.");

        loadAddons();

        Objects.requireNonNull(getCommand("bprison")).setExecutor(new BPrisonV2Command());
        Objects.requireNonNull(getCommand("bprison")).setTabCompleter(new BPrisonV2TabCompleter());

        getLogger().info("BPrisonV2 enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("BPrisonV2 disabled.");
    }

    public static BPrisonV2 getInstance() {
        return instance;
    }

    public File getAddonsFolder() {
        return addonsFolder;
    }

    // ========== Addon Load System ==========

    private record PluginMetadata(String name, File file, List<String> depends) {}

    private PluginMetadata readPluginMetadata(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            JarEntry entry = jar.getJarEntry("plugin.yml");
            if (entry == null) return null;

            try (InputStream input = jar.getInputStream(entry)) {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(new InputStreamReader(input));
                String name = config.getString("name");
                List<String> depends = config.getStringList("depend");
                return new PluginMetadata(name, jarFile, depends);
            }
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Failed to read plugin.yml from " + jarFile.getName(), e);
            return null;
        }
    }

    private List<PluginMetadata> sortAddonsByDependencies(List<PluginMetadata> addons) {
        Map<String, PluginMetadata> nameToMeta = new HashMap<>();
        for (PluginMetadata meta : addons) nameToMeta.put(meta.name, meta);

        List<PluginMetadata> sorted = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        for (PluginMetadata meta : addons) {
            if (!visited.contains(meta.name)) {
                visit(meta, nameToMeta, visited, sorted, new HashSet<>());
            }
        }

        return sorted;
    }

    private void visit(PluginMetadata meta, Map<String, PluginMetadata> all, Set<String> visited, List<PluginMetadata> sorted, Set<String> path) {
        if (visited.contains(meta.name)) return;
        if (path.contains(meta.name)) {
            throw new RuntimeException("Cyclic dependency detected: " + meta.name);
        }

        path.add(meta.name);
        for (String dep : meta.depends) {
            PluginMetadata depMeta = all.get(dep);
            if (depMeta != null) {
                visit(depMeta, all, visited, sorted, path);
            }
        }
        path.remove(meta.name);

        visited.add(meta.name);
        sorted.add(meta);
    }

    private void loadAddons() {
        File[] jars = addonsFolder.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            getLogger().info("No addons found.");
            return;
        }

        List<PluginMetadata> metas = new ArrayList<>();
        for (File jar : jars) {
            PluginMetadata meta = readPluginMetadata(jar);
            if (meta != null) {
                metas.add(meta);
            }
        }

        List<PluginMetadata> sorted = sortAddonsByDependencies(metas);

        for (PluginMetadata meta : sorted) {
            try {
                Plugin plugin = Bukkit.getPluginManager().loadPlugin(meta.file);
                if (plugin == null) {
                    getLogger().warning("Failed to load addon: " + meta.file.getName());
                    continue;
                }
                Bukkit.getPluginManager().enablePlugin(plugin);
                getLogger().info("Loaded addon: " + plugin.getName());
            } catch (InvalidPluginException | InvalidDescriptionException e) {
                getLogger().log(Level.SEVERE, "Error loading addon: " + meta.file.getName(), e);
            }
        }
    }
}
