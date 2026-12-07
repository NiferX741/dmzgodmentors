package com.niferx.dmzgodmentors.mentor;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class MentorInvites {
    private static final String KEY = DmzGodMentorsMod.MOD_ID + "_invites";

    private MentorInvites() {
    }

    public static Set<ResourceLocation> get(Player player) {
        LinkedHashSet<ResourceLocation> ids = new LinkedHashSet<>();
        ListTag list = player.getPersistentData().getList(KEY, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null && SaiyanMentors.ORDERED.containsKey(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

    public static boolean toggle(Player player, ResourceLocation id) {
        LinkedHashSet<ResourceLocation> ids = new LinkedHashSet<>(get(player));
        boolean added = ids.add(id);
        if (!added) {
            ids.remove(id);
        }
        save(player, ids);
        return added;
    }

    public static List<ResourceLocation> missing(Player player, int needed) {
        Set<ResourceLocation> invited = get(player);
        if (invited.size() >= needed) {
            return List.of();
        }
        ArrayList<ResourceLocation> missing = new ArrayList<>();
        for (ResourceLocation id : SaiyanMentors.ORDERED.keySet()) {
            if (!invited.contains(id)) {
                missing.add(id);
            }
        }
        return missing;
    }

    public static List<ResourceLocation> chosen(Player player, int needed) {
        ArrayList<ResourceLocation> chosen = new ArrayList<>();
        Set<ResourceLocation> invited = get(player);
        for (ResourceLocation id : SaiyanMentors.ORDERED.keySet()) {
            if (invited.contains(id)) {
                chosen.add(id);
            }
            if (chosen.size() >= needed) {
                break;
            }
        }
        return chosen;
    }

    private static void save(Player player, Set<ResourceLocation> ids) {
        ListTag list = new ListTag();
        for (ResourceLocation id : ids) {
            list.add(StringTag.valueOf(id.toString()));
        }
        player.getPersistentData().put(KEY, list);
    }
}
