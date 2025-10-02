package org.bnjrKemal.mineV2.Events;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class MineBreakEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    boolean bool = false;
    private final Player player;
    private final Block block;

    public MineBreakEvent(Player player, Block block) {
        this.player = player;
        this.block = block;
    }

    public Player getPlayer() {
        return player;
    }

    public Block getBlock() {return block;}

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
