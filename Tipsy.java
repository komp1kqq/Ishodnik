package com.github.ysbbbbbb.kaleidoscopetavern.effect;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 微醺叠加：每喝一次含微醺的酒升一级（最多三级），时长累加。
 * Slightly Tipsy stacks: every further drink raises the stage (three stages) and adds up the time.
 * <p>
 * 效果等级 / amplifier: 0 = I, 1 = II, 2 = III (最大 / maximum)
 */
public final class Tipsy {
    public static final int MAX_AMPLIFIER = 2;
    /** 累加时长上限 40 分钟 / accumulated time is capped at 40 minutes */
    public static final int MAX_DURATION = 40 * 60 * 20;
    /** 三级时的眩晕时长 / length of one nausea wave at stage III */
    public static final int NAUSEA_DURATION = 12 * 20;

    private Tipsy() {
    }

    public static boolean isTipsy(MobEffectInstance instance) {
        return instance.getEffect().value() == ModEffects.SLIGHTLY_TIPSY.get();
    }

    /**
     * 喝下一份微醺
     *
     * @param before 喝之前身上的微醺效果（副本），没有则为 null / the effect held before this drink, if any
     * @param dose   本次饮品带来的微醺 / the dose carried by this drink
     */
    public static void drink(LivingEntity entity, @Nullable MobEffectInstance before, MobEffectInstance dose) {
        MobEffectInstance result = before == null ? dose : accumulate(before, dose);
        entity.addEffect(result);
        // 刚达到或续上最高级时立即来一阵眩晕 / start a nausea wave right away at the top stage
        if (result.getAmplifier() >= MAX_AMPLIFIER) {
            entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_DURATION, 0));
        }
    }

    private static MobEffectInstance accumulate(MobEffectInstance before, MobEffectInstance dose) {
        int amplifier = Math.max(before.getAmplifier(), Math.min(MAX_AMPLIFIER, before.getAmplifier() + 1));
        int duration;
        if (before.isInfiniteDuration() || dose.isInfiniteDuration()) {
            duration = MobEffectInstance.INFINITE_DURATION;
        } else {
            duration = Math.max(before.getDuration(), Math.min(MAX_DURATION, before.getDuration() + dose.getDuration()));
        }
        return new MobEffectInstance(ModEffects.SLIGHTLY_TIPSY, duration, amplifier);
    }
}
