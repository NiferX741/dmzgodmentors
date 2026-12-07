package com.niferx.dmzgodmentors.client;

import com.niferx.dmzgodmentors.entity.MasterGotenKidEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class GotenKidModel extends GeoModel<MasterGotenKidEntity> {
    private static final ResourceLocation MODEL =
            new ResourceLocation("dragonminez", "geo/entity/sagas/saga_kid_goku.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("dragonminez", "textures/entity/sagas/saga_goten.png");
    private static final ResourceLocation ANIMATION =
            new ResourceLocation("dragonminez", "animations/entity/master/masters.animation.json");

    @Override
    public ResourceLocation getModelResource(MasterGotenKidEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(MasterGotenKidEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(MasterGotenKidEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(MasterGotenKidEntity animatable, long instanceId, AnimationState<MasterGotenKidEntity> animationState) {
        CoreGeoBone head = this.getAnimationProcessor().getBone("head");
        if (head == null) {
            return;
        }
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(data.headPitch() * ((float) Math.PI / 180F));
        head.setRotY(data.netHeadYaw() * ((float) Math.PI / 180F));
    }
}
