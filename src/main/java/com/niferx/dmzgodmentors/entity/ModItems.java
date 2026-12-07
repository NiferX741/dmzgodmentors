package com.niferx.dmzgodmentors.entity;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DmzGodMentorsMod.MOD_ID);

    public static final RegistryObject<Item> GOTEN_KID_SPAWN_EGG = ITEMS.register("goten_kid_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOTEN_KID, 0x1B1B1B, 0xE07020, new Item.Properties()));

    private ModItems() {
    }

    @SubscribeEvent
    public static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GOTEN_KID_SPAWN_EGG);
        }
    }
}
