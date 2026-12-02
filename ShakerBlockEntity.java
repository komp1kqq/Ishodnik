package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ShakerBlockEntity extends BaseBlockEntity {
    private ShakerData data = ShakerData.EMPTY;

    public ShakerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SHAKER_BE.get(), pos, state);
    }

    public ShakerData getData() {
        return this.data;
    }

    public void setData(ShakerData data) {
        this.data = data;
        this.refresh();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.data = input.read("shaker", ShakerData.CODEC).orElse(ShakerData.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("shaker", ShakerData.CODEC, this.data);
    }
}
