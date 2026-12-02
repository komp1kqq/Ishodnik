package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.PotionContents;
import com.github.ysbbbbbb.kaleidoscopetavern.effect.Tipsy;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModEffects;
import com.github.ysbbbbbb.kaleidoscopetavern.init.tag.TagMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 鸡尾酒：直接右键饮用，潜行右键放置
 */
public class CocktailItem extends BlockItem {
    public CocktailItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) {
            return super.useOn(context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // 奶昔类鸡尾酒先移除一个已有效果，再给予自身效果
        if (!level.isClientSide() && stack.is(TagMod.MILK_COCKTAIL)) {
            removeOneEffect(entity);
        }
        // 记录喝之前的微醺与本次带来的微醺（必须在物品被消耗前读取）
        MobEffectInstance before = null;
        MobEffectInstance dose = null;
        if (!level.isClientSide()) {
            MobEffectInstance current = entity.getEffect(ModEffects.SLIGHTLY_TIPSY);
            before = current == null ? null : new MobEffectInstance(current);
            dose = tipsyDose(stack);
        }
        // 没有携带效果数据的鸡尾酒（例如通过指令获得）使用默认效果
        if (!level.isClientSide() && !stack.has(DataComponents.POTION_CONTENTS)) {
            List.copyOf(Cocktails.defaultEffects(this)).forEach(entity::addEffect);
        }
        ItemStack remaining = super.finishUsingItem(stack, level, entity);
        // 原版给完效果后再叠加微醺
        if (dose != null) {
            Tipsy.drink(entity, before, dose);
        }
        return remaining;
    }

    /**
     * 这杯鸡尾酒带有的微醺效果，没有则返回 null
     */
    private MobEffectInstance tipsyDose(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        Iterable<MobEffectInstance> effects = contents != null ? contents.getAllEffects() : Cocktails.defaultEffects(this);
        for (MobEffectInstance instance : effects) {
            if (Tipsy.isTipsy(instance)) {
                return new MobEffectInstance(instance);
            }
        }
        return null;
    }

    /**
     * 随机移除一个效果：优先负面效果，其次中性效果，最后才是正面效果
     */
    private static void removeOneEffect(LivingEntity entity) {
        for (MobEffectCategory category : List.of(MobEffectCategory.HARMFUL, MobEffectCategory.NEUTRAL, MobEffectCategory.BENEFICIAL)) {
            List<Holder<MobEffect>> found = entity.getActiveEffects().stream()
                    .map(MobEffectInstance::getEffect)
                    .filter(effect -> effect.value().getCategory() == category)
                    .toList();
            if (!found.isEmpty()) {
                entity.removeEffect(found.get(entity.getRandom().nextInt(found.size())));
                return;
            }
        }
    }
}
