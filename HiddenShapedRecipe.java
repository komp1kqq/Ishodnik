package com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

/**
 * 隐藏的工作台有序配方：能合成，但不出现在配方书、JEI 和 REI 里。
 * A shaped workbench recipe that works but is not listed in the recipe book, JEI or REI
 * (special, not placeable and without any recipe display).
 */
public record HiddenShapedRecipe(ShapedRecipePattern pattern, ItemStackTemplate result) implements CraftingRecipe {
    public static final MapCodec<HiddenShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ShapedRecipePattern.MAP_CODEC.forGetter(HiddenShapedRecipe::pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(HiddenShapedRecipe::result)
    ).apply(instance, HiddenShapedRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HiddenShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, HiddenShapedRecipe::pattern,
            ItemStackTemplate.STREAM_CODEC, HiddenShapedRecipe::result,
            HiddenShapedRecipe::new
    );

    public static final RecipeSerializer<HiddenShapedRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return this.pattern.matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return this.result.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return ModRecipes.HIDDEN_SHAPED_SERIALIZER.get();
    }
}
