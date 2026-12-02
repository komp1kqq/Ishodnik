package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.ShakerDisplayUtil;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class ShakerDisplay extends BasicDisplay {
    public static final CategoryIdentifier<ShakerDisplay> ID = CategoryIdentifier.of(KaleidoscopeTavern.MOD_ID, "plugin/shaker");

    public static final DisplaySerializer<ShakerDisplay> SERIALIZER = DisplaySerializer.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Identifier.CODEC.fieldOf("location").forGetter(ShakerDisplay::locationOrEmpty),
                    EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(ShakerDisplay::getInputEntries),
                    EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(ShakerDisplay::getOutputEntries),
                    Codec.INT.listOf().fieldOf("colors").forGetter(ShakerDisplay::getColors),
                    Codec.BOOL.fieldOf("ordered").forGetter(ShakerDisplay::isOrdered)
            ).apply(instance, ShakerDisplay::new)),
            StreamCodec.composite(
                    Identifier.STREAM_CODEC, ShakerDisplay::locationOrEmpty,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), ShakerDisplay::getInputEntries,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), ShakerDisplay::getOutputEntries,
                    ByteBufCodecs.INT.apply(ByteBufCodecs.list()), ShakerDisplay::getColors,
                    ByteBufCodecs.BOOL, ShakerDisplay::isOrdered,
                    ShakerDisplay::new
            ));

    private final List<Integer> colors;
    private final boolean ordered;

    public ShakerDisplay(Identifier location, List<EntryIngredient> inputs, List<EntryIngredient> outputs,
                         List<Integer> colors, boolean ordered) {
        super(inputs, outputs, Optional.of(location));
        this.colors = colors;
        this.ordered = ordered;
    }

    public ShakerDisplay(RecipeHolder<ShakerRecipe> holder) {
        this(holder.id().identifier(),
                holder.value().ingredients().stream()
                        .map(ingredient -> EntryIngredients.ofItemStacks(ShakerDisplayUtil.inputs(ingredient)))
                        .toList(),
                List.of(EntryIngredients.of(ShakerDisplayUtil.output(holder.value()))),
                holder.value().ingredients().stream().map(ShakerDisplayUtil::color).toList(),
                holder.value().ordered());
    }

    private Identifier locationOrEmpty() {
        return getDisplayLocation().orElse(Identifier.withDefaultNamespace("air"));
    }

    public List<Integer> getColors() {
        return colors;
    }

    public boolean isOrdered() {
        return ordered;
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
