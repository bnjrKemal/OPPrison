package org.bnjrKemal.mineV2;

import org.bnjrKemal.bPrisonV2.BPrisonV2;
import org.bnjrKemal.chunkV2.ChunkV2;
import org.bnjrKemal.mineV2.Events.MineBreakEvent;
import org.bnjrKemal.mineV2.Events.MineExpandEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.bnjrKemal.mineV2.MineV2.getLocations;

public class MineListener implements Listener {

    private static final Map<UUID, BukkitTask> tasks = new HashMap<>();

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        UUID uuid = e.getPlayer().getUniqueId();
        cancel(uuid);
        if (MineV2.getInstance().getConfigManager().getConfig().getBoolean("autoReset")){
            long delay = resetCooldowns(e.getPlayer());
            BukkitTask task = Bukkit.getScheduler().runTaskLater(BPrisonV2.getInstance(), () -> {
                AutoReset.reset(uuid);
                tasks.remove(uuid);
            }, delay);
            tasks.put(uuid, task);
        }
        if (MineV2.getInstance().getConfigManager().getConfig().getBoolean("giveMineOnJoin")){
            if(!MineV2.getInstance().getDatabaseManager().hasPlayerMine(uuid))
                e.getPlayer().sendMessage(MineManager.create(uuid));
        }
        Utils.loadLocations(uuid);
    }

    private long resetCooldowns(@NotNull Player player) {
        for (PermissionAttachmentInfo permissionInfo : player.getEffectivePermissions()) {
            String perm = permissionInfo.getPermission();

            if (perm.startsWith("mine.reset.")) {
                String suffix = perm.substring("mine.reset.".length());

                try {
                    return Integer.parseInt(suffix);
                } catch (NumberFormatException ignored) {}
            }
        }

        int defaultSeconds = MineV2.getInstance().getConfigManager().getConfig().getInt("resetCooldownSeconds", 300);
        return defaultSeconds * 20L;
    }


    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        cancel(e.getPlayer().getUniqueId());
    }

    private void cancel(UUID uuid) {
        BukkitTask task = tasks.remove(uuid);
        if (task != null) task.cancel();
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        UUID uuid = e.getPlayer().getUniqueId();
        DatabaseManager.PlayerMineData mine = MineV2.getInstance().getDatabaseManager().getPlayerMine(uuid);
        if (mine == null) return;
        e.setExpToDrop(0);
        Location blockLoc = e.getBlock().getLocation();
        if(!getLocations().get(uuid).contains(blockLoc)){
            e.setCancelled(true);
            if(e.getPlayer().isOp()) e.setCancelled(false);
            return;
        }
        MineBreakEvent event = new MineBreakEvent(Bukkit.getPlayer(uuid), e.getBlock());
        Bukkit.getPluginManager().callEvent(event);
        if(!event.isCancelled()) {
            e.setDropItems(false);
            return;
        }
        e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if(!ChunkV2.getAPI().getPrisonWorld().equals(e.getBlock().getWorld())) return;
        e.setCancelled(true);
        if(e.getPlayer().isOp()) e.setCancelled(false);
    }

    @EventHandler
    public void onExpand(MineExpandEvent e) {
        UUID uuid = e.getPlayer().getUniqueId();
        Utils.loadLocations(uuid);
    }



}
