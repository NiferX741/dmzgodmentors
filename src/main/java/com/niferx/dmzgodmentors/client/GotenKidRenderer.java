package com.niferx.dmzgodmentors.client;

import com.niferx.dmzgodmentors.DmzGodMentorsMod;
import com.niferx.dmzgodmentors.entity.MasterGotenKidEntity;
import com.niferx.dmzgodmentors.entity.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mod.EventBusSubscriber(modid = DmzGodMentorsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class GotenKidRenderer extends GeoEntityRenderer<MasterGotenKidEntity> {
    public GotenKidRenderer(EntityRendererProvider.Context context) {
        super(context, new GotenKidModel());
        this.shadowRadius = 0.25F;
        this.withScale(0.7F);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GOTEN_KID.get(), GotenKidRenderer::new);
    }
}
