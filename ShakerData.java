package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 雪克杯内容：最多三种原料，以及调好的成品。作为数据组件保存在物品上。
 */
public record ShakerData(List<ItemStack> ingredients, ItemStack result) {
    public static final int SIZE = 3;
    public static final ShakerData EMPTY = new ShakerData(List.of(), ItemStack.EMPTY);

    public static final Codec<ShakerData> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("ingredients").forGetter(ShakerData::ingredients),
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("result", ItemStack.EMPTY).forGetter(ShakerData::result)
    ).apply(i, ShakerData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShakerData> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), ShakerData::ingredients,
            ItemStack.OPTIONAL_STREAM_CODEC, ShakerData::result,
            ShakerData::new
    );

    public ShakerData withIngredient(ItemStack stack) {
        List<ItemStack> list = new ArrayList<>(this.ingredients);
        list.add(stack.copyWithCount(1));
        return new ShakerData(List.copyOf(list), this.result);
    }

    public boolean isFull() {
        return this.ingredients.size() >= SIZE;
    }

    public boolean hasResult() {
        return !this.result.isEmpty();
    }

    public boolean isEmpty() {
        return this.ingredients.isEmpty() && this.result.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ShakerData data) || data.ingredients.size() != this.ingredients.size()) {
            return false;
        }
        for (int i = 0; i < this.ingredients.size(); i++) {
            if (!ItemStack.matches(this.ingredients.get(i), data.ingredients.get(i))) {
                return false;
            }
        }
        return ItemStack.matches(this.result, data.result);
    }

    @Override
    public int hashCode() {
        int hash = ItemStack.hashItemAndComponents(this.result);
        for (ItemStack stack : this.ingredients) {
            hash = 31 * hash + ItemStack.hashItemAndComponents(stack);
        }
        return hash;
    }
}
