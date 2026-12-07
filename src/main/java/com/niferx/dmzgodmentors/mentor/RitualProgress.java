package com.niferx.dmzgodmentors.mentor;

import net.minecraft.server.level.ServerPlayer;

public final class RitualProgress {
    public static final int REQUIRED = 3;
    private static final String KEY = "dmzgodmentors_god_rituals";

    private RitualProgress() {
    }

    public static int get(ServerPlayer player) {
        return player.getPersistentData().getInt(KEY);
    }

    public static boolean unlocked(ServerPlayer player) {
        return get(player) >= REQUIRED;
    }

    public static int increment(ServerPlayer player) {
        int next = get(player) + 1;
        player.getPersistentData().putInt(KEY, next);
        return next;
    }
}
