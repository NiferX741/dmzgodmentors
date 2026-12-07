package com.niferx.dmzgodmentors.entity;

import com.dragonminez.common.init.entities.MastersEntity;
import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DmzGodMentorsMod.MOD_ID);

    public static final RegistryObject<EntityType<MasterGotenKidEntity>> GOTEN_KID = ENTITIES.register("master_goten_kid",
            () -> EntityType.Builder.of(MasterGotenKidEntity::new, MobCategory.MISC)
                    .sized(0.45F, 1.15F)
                    .clientTrackingRange(10)
                    .build("master_goten_kid"));

    private ModEntities() {
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(GOTEN_KID.get(), MastersEntity.createAttributes().build());
    }
}
