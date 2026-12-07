package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class StatsAccess {
    private StatsAccess() {
    }

    public static StatsData get(Player player) {
        return player.getCapability(StatsCapability.INSTANCE).orElse(null);
    }

    public static void sync(ServerPlayer player) {
        NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
    }
}
