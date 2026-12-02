package com.github.ysbbbbbb.kaleidoscopetavern.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;

/**
 * 果汁：不需要在酒桶中酿造，没有品质等级；喝下后恢复饱食度并给予固定效果。
 * 饮用后返还空瓶，和酒一样可以放置。
 */
public class JuiceItem extends DrinkBlockItem {
    public JuiceItem(Identifier id, Block block, int nutrition, MobEffectInstance... effects) {
        super(block, drinkProperties(id).food(
                new FoodProperties.Builder().nutrition(nutrition).saturationModifier(0.4F).alwaysEdible().build(),
                consumable(effects)));
    }

    private static Consumable consumable(MobEffectInstance[] effects) {
        var builder = Consumables.defaultDrink();
        for (MobEffectInstance effect : effects) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(effect));
        }
        return builder.build();
    }
}
