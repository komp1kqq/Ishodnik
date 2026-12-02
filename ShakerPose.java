package com.github.ysbbbbbb.kaleidoscopetavern.mixology.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * 摇酒时的手臂姿势。通过 META-INF/enumextensions.json 注入到 {@link HumanoidModel.ArmPose}
 */
public final class ShakerPose {
    public static final EnumProxy<HumanoidModel.ArmPose> SHAKING = new EnumProxy<>(
            HumanoidModel.ArmPose.class, false, false, (IArmPoseTransformer) (model, state, arm) -> {
                float swing = Mth.sin(state.ageInTicks * 1.5F) * 0.25F;
                if (arm == HumanoidArm.RIGHT) {
                    model.rightArm.xRot = 1.375F * Mth.PI - Mth.PI * swing;
                    model.rightArm.zRot = -Mth.PI * 0.05F;
                } else {
                    model.leftArm.xRot = 1.375F * Mth.PI + Mth.PI * swing;
                    model.leftArm.zRot = Mth.PI * 0.05F;
                }
            });

    private ShakerPose() {
    }
}
