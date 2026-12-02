package com.github.ysbbbbbb.kaleidoscopetavern.client.event;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 二、三级微醺走路时左右踉跄；潜行时不会。
 * Stages II and III make the player stagger sideways while walking (not while sneaking).
 */
@EventBusSubscriber(modid = KaleidoscopeTavern.MOD_ID, value = Dist.CLIENT)
public class TipsyStumbleEvent {
    /** 低于该水平速度视为站着不动 / below this squared speed the player counts as standing still */
    private static final double WALKING_SPEED_SQR = 0.0036;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.isPaused()) {
            return;
        }
        MobEffectInstance tipsy = player.getEffect(ModEffects.SLIGHTLY_TIPSY);
        if (tipsy == null || tipsy.getAmplifier() < 1) {
            return;
        }
        if (!player.onGround() || player.isShiftKeyDown() || player.isPassenger()) {
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        if (motion.horizontalDistanceSqr() < WALKING_SPEED_SQR) {
            return;
        }
        double strength = tipsy.getAmplifier() >= 2 ? 0.028 : 0.012;
        double sway = Math.sin(player.tickCount / 11.0) * 0.7 + Math.sin(player.tickCount / 4.7) * 0.3;
        double yaw = Math.toRadians(player.getYRot());
        player.setDeltaMovement(motion.add(Math.cos(yaw) * sway * strength, 0, Math.sin(yaw) * sway * strength));
    }
}
