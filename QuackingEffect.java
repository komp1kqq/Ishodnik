package com.github.ysbbbbbb.kaleidoscopetavern.effect;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 嘎嘎叫：效果持续期间不断发出鸭叫声，周围的人也能听到
 */
public class QuackingEffect extends BaseEffect {
    /**
     * 录音一轮的长度（刻）
     */
    private static final int CYCLE = 120;
    /**
     * 录音中每一声鸭叫出现的时刻（刻）
     */
    private static final int[] QUACK_TICKS = {0, 8, 24, 45, 51, 67, 96, 104};

    public QuackingEffect(int color) {
        super(MobEffectCategory.NEUTRAL, color);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity livingEntity, int amplifier) {
        level.playSound(null, livingEntity.blockPosition(), ModSounds.QUACK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 剩余时间递减，因此取相反数得到递增的节拍
        int phase = Math.floorMod(-duration, CYCLE);
        for (int tick : QUACK_TICKS) {
            if (tick == phase) {
                return true;
            }
        }
        return false;
    }
}
