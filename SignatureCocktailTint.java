package com.github.ysbbbbbb.kaleidoscopetavern.mixology.client;

import com.github.ysbbbbbb.kaleidoscopetavern.mixology.GlassBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 放置的特调鸡尾酒按混合颜色着色
 */
public class SignatureCocktailTint implements BlockTintSource {
    private static final int DEFAULT_COLOR = 0xFF5555FF;

    @Override
    public int color(BlockState state) {
        return DEFAULT_COLOR;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof GlassBlockEntity be) {
            PotionContents contents = be.getStack().get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
                return 0xFF000000 | contents.getColor();
            }
        }
        return DEFAULT_COLOR;
    }
}
