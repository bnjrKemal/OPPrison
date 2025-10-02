package org.bnjrKemal.mineV2.Events;

import org.bnjrKemal.mineV2.DatabaseManager;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class MineExpandEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final DatabaseManager.PlayerMineData data;

    public MineExpandEvent(Player player, DatabaseManager.PlayerMineData data) {
        this.player = player;
        this.data = data;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public DatabaseManager.PlayerMineData getPlayerMine() {
        return data;
    }
}