package com.niferx.dmzgodmentors.mentor;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

public final class SaiyanMentors {
    public static final Map<ResourceLocation, String> ORDERED = new LinkedHashMap<>();
    private static final Map<String, ResourceLocation> BY_MASTER_NAME = new HashMap<>();

    static {
        link("goku", new ResourceLocation("dragonminez", "master_goku"), "master_goku");
        link("vegeta", new ResourceLocation("dragonminez", "master_vegeta"), "master_vegeta");
        link("gohan", new ResourceLocation("dragonminez", "master_gohan"), "master_gohan");
        link("trunks", new ResourceLocation("dragonminez", "master_trunks"), "master_trunks");
        link("goten", new ResourceLocation(DmzGodMentorsMod.MOD_ID, "master_goten_kid"), "master_goten_kid");
    }

    private static void link(String masterName, ResourceLocation id, String key) {
        ORDERED.put(id, key);
        BY_MASTER_NAME.put(masterName, id);
    }

    public static ResourceLocation byMasterName(String masterName) {
        return masterName == null ? null : BY_MASTER_NAME.get(masterName);
    }

    private SaiyanMentors() {
    }

    public static boolean isMentor(Entity entity) {
        return entity != null && ORDERED.containsKey(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    public static Component name(ResourceLocation id) {
        String key = ORDERED.get(id);
        if (key == null) {
            return Component.literal(id.getPath());
        }
        return Component.translatable("mentor.dmzgodmentors." + key);
    }

    public static EntityType<?> type(ResourceLocation id) {
        return ForgeRegistries.ENTITY_TYPES.getValue(id);
    }
}
