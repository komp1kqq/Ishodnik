package com.github.ysbbbbbb.kaleidoscopetavern.mixology.client;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 摇酒动画：第一人称手持物品晃动，第三人称使用自定义手臂姿势
 */
@EventBusSubscriber(modid = KaleidoscopeTavern.MOD_ID, value = Dist.CLIENT)
public class ShakerItemExtensions {
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                if (entity.getUsedItemHand() == hand && entity.getUseItemRemainingTicks() > 0) {
                    return ShakerPose.SHAKING.getValue();
                }
                // null 表示使用默认姿势
                return null;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                if (player.getUseItemRemainingTicks() <= 0 || player.getUseItem() != stack) {
                    return false;
                }
                float offset = Mth.sin((player.tickCount + partialTick) * 1.5F) * 0.25F;
                poseStack.translate(arm == HumanoidArm.RIGHT ? 0.56 : -0.56, -0.52 - offset * 0.6, -0.72);
                poseStack.mulPose(Axis.XN.rotationDegrees(-15));
                return true;
            }
        }, ModItems.SHAKER.get());
    }
}
