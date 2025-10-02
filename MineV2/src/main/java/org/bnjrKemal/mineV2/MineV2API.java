package org.bnjrKemal.mineV2;

import org.bukkit.Location;

import java.util.List;
import java.util.UUID;

public class MineV2API {

    public MineV2 getInstance() {
        return MineV2.getInstance();
    }

    public List<Location> getMineBlocks(UUID uuid){
        return MineV2.getLocations().get(uuid);
    }

}
