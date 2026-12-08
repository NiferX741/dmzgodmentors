package com.niferx.dmzgodmentors.mentor;

import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.GodRitualHelper;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;

/**
 * Half-Saiyan support stays dormant unless that addon is actually loaded.
 * This mod does not require it.
 */
public final class HalfSaiyanCompat {
    public static final String MOD_ID = "dmzhalfsaiyan";
    public static final String RACE_ID = "halfsaiyan";

    private HalfSaiyanCompat() {
    }

    public static boolean installed() {
        ModList mods = ModList.get();
        return mods.isLoaded(MOD_ID) || mods.getModContainerById(MOD_ID).isPresent();
    }

    public static boolean eligible(StatsData data) {
        if (GodRitualHelper.isSaiyan(data)) {
            return true;
        }
        if (!installed() || data == null || data.getCharacter() == null) {
            return false;
        }
        String race = data.getCharacter().getRaceName();
        return race != null && RACE_ID.equalsIgnoreCase(race);
    }

    public static Component rejection() {
        String key = installed()
                ? "message.dmzgodmentors.not_saiyan_half"
                : "message.dmzgodmentors.not_saiyan";
        return Component.translatable(key);
    }
}
