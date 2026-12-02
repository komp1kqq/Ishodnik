package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.api.blockentity.IPressingTub;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.PressingTubRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class PressingTubDisplay extends BasicDisplay {
    public static final CategoryIdentifier<PressingTubDisplay> ID = CategoryIdentifier.of(KaleidoscopeTavern.MOD_ID, "plugin/pressing_tub");

    public static final DisplaySerializer<PressingTubDisplay> SERIALIZER = DisplaySerializer.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Identifier.CODEC.fieldOf("location").forGetter(PressingTubDisplay::locationOrEmpty),
                    EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(PressingTubDisplay::getInputEntries),
                    EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(PressingTubDisplay::getOutputEntries),
                    Codec.INT.fieldOf("press_count").forGetter(PressingTubDisplay::getPressCount)
            ).apply(instance, PressingTubDisplay::new)),
            StreamCodec.composite(
                    Identifier.STREAM_CODEC, PressingTubDisplay::locationOrEmpty,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), PressingTubDisplay::getInputEntries,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), PressingTubDisplay::getOutputEntries,
                    ByteBufCodecs.INT, PressingTubDisplay::getPressCount,
                    PressingTubDisplay::new
            ));

    private final int pressCount;

    public PressingTubDisplay(Identifier location, List<EntryIngredient> inputs, List<EntryIngredient> outputs, int pressCount) {
        super(inputs, outputs, Optional.of(location));
        this.pressCount = pressCount;
    }

    public PressingTubDisplay(RecipeHolder<PressingTubRecipe> holder) {
        this(holder.id().identifier(),
                List.of(EntryIngredients.ofItemStacks(holder.value().input().getValues().stream()
                        .map(item -> new ItemStack(item, pressCountOf(holder.value())))
                        .toList())),
                List.of(EntryIngredients.of(new ItemStack(holder.value().getFluid().getBucket()))),
                pressCountOf(holder.value()));
    }

    private static int pressCountOf(PressingTubRecipe recipe) {
        return (IPressingTub.MAX_FLUID_AMOUNT + recipe.getFluidAmount() - 1) / recipe.getFluidAmount();
    }

    private Identifier locationOrEmpty() {
        return getDisplayLocation().orElse(Identifier.withDefaultNamespace("air"));
    }

    public int getPressCount() {
        return pressCount;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return ID;
    }

    @Override
    public @Nullable DisplaySerializer<? extends Display> getSerializer() {
        return SERIALIZER;
    }
}
