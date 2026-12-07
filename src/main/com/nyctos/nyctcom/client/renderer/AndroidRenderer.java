package com.nyctos.nyctcom.client.renderer;

import com.nyctos.nyctcom.NyctcomMod;
import com.nyctos.nyctcom.entity.AndroidEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class AndroidRenderer extends HumanoidMobRenderer<AndroidEntity, PlayerModel<AndroidEntity>> {

    private static final ResourceLocation ANDROID_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(NyctcomMod.MOD_ID, "textures/entity/android.png");

    public AndroidRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(
            this,
            new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            context.getModelManager()
        ));
    }

    @Override
    public ResourceLocation getTextureLocation(AndroidEntity entity) {
        return ANDROID_TEXTURE;
    }

    @Override
    protected void prepareModel(AndroidEntity entity, PlayerModel<AndroidEntity> model, float partialTick) {
        HumanoidModel.ArmPose mainPose = HumanoidModel.ArmPose.EMPTY;
        HumanoidModel.ArmPose offPose = HumanoidModel.ArmPose.EMPTY;

        if (entity.isAggressive()) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                mainPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            } else {
                offPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        }

        if (entity.getMainArm() == HumanoidArm.RIGHT) {
            model.rightArmPose = mainPose;
            model.leftArmPose = offPose;
        } else {
            model.leftArmPose = mainPose;
            model.rightArmPose = offPose;
        }

        model.setAllVisible(true);
        model.hat.visible = true;
        model.jacket.visible = true;
        model.leftSleeve.visible = true;
        model.rightSleeve.visible = true;
        model.leftPants.visible = true;
        model.rightPants.visible = true;

        ItemStack held = entity.getItemInHand(InteractionHand.MAIN_HAND);
        if (!held.isEmpty()) {
            model.crouching = entity.isCrouching();
        }
    }
}
