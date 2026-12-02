package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 保存放置的鸡尾酒物品，从而保留特调鸡尾酒的效果和颜色
 */
public class GlassBlockEntity extends BaseBlockEntity {
    private ItemStack stack = ItemStack.EMPTY;

    public GlassBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GLASS_BE.get(), pos, state);
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
        this.refresh();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.stack = input.read("stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        // 客户端收到数据后需要重新渲染方块颜色
        if (this.level != null && this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("stack", ItemStack.OPTIONAL_CODEC, this.stack);
    }
}
