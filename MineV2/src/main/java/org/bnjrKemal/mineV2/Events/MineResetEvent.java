package org.bnjrKemal.mineV2.Events;

import org.bnjrKemal.mineV2.DatabaseManager;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class MineResetEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final DatabaseManager.PlayerMineData data;
    private boolean bool;

    public MineResetEvent(Player player, DatabaseManager.PlayerMineData data) {
        this.bool = false;
        this.player = player;
        this.data = data;
    }

    public Player getPlayer() {
        return player;
    }

    public DatabaseManager.PlayerMineData getPlayerMine() {
        return data;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public boolean isCancelled() {
        return bool;
    }

    @Override
    public void setCancelled(boolean b) {
        bool = b;
    }
}