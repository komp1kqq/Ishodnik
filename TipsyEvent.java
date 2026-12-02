package com.github.ysbbbbbb.kaleidoscopetavern.event;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.effect.Tipsy;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 三级微醺：缓慢 + 阵发眩晕。放在玩家 tick 事件里，避免在 applyEffectTick 内增删效果。
 * Stage III: slowness plus waves of nausea (done here, effects must not be added from applyEffectTick).
 */
@EventBusSubscriber(modid = KaleidoscopeTavern.MOD_ID)
public class TipsyEvent {
    /** 每 20 秒一阵眩晕 / one nausea wave every 20 seconds */
    private static final int NAUSEA_PERIOD = 20 * 20;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        MobEffectInstance tipsy = player.getEffect(ModEffects.SLIGHTLY_TIPSY);
        if (tipsy == null || tipsy.getAmplifier() < Tipsy.MAX_AMPLIFIER) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0, true, false, true));
        if (player.tickCount % NAUSEA_PERIOD == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, Tipsy.NAUSEA_DURATION, 0));
        }
    }
}
