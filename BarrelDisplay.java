package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.BarrelRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BarrelDisplay extends BasicDisplay {
    public static final CategoryIdentifier<BarrelDisplay> ID = CategoryIdentifier.of(KaleidoscopeTavern.MOD_ID, "plugin/barrel");

    public static final DisplaySerializer<BarrelDisplay> SERIALIZER = DisplaySerializer.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Identifier.CODEC.fieldOf("location").forGetter(BarrelDisplay::locationOrEmpty),
                    EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(BarrelDisplay::getInputEntries),
                    EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(BarrelDisplay::getOutputEntries),
                    EntryIngredient.codec().fieldOf("carrier").forGetter(BarrelDisplay::getCarrier)
            ).apply(instance, BarrelDisplay::new)),
            StreamCodec.composite(
                    Identifier.STREAM_CODEC, BarrelDisplay::locationOrEmpty,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), BarrelDisplay::getInputEntries,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), BarrelDisplay::getOutputEntries,
                    EntryIngredient.streamCodec(), BarrelDisplay::getCarrier,
                    BarrelDisplay::new
            ));

    private final EntryIngredient carrier;

    public BarrelDisplay(Identifier location, List<EntryIngredient> inputs, List<EntryIngredient> outputs, EntryIngredient carrier) {
        super(inputs, outputs, Optional.of(location));
        this.carrier = carrier;
    }

    public BarrelDisplay(RecipeHolder<BarrelRecipe> holder) {
        this(holder.id().identifier(),
                inputsOf(holder.value()),
                List.of(EntryIngredients.of(holder.value().result().withCount(16).create())),
                stacksOf(holder.value().carrier(), 1));
    }

    /**
     * 第一项固定为流体桶，其后是物品原料
     */
    private static List<EntryIngredient> inputsOf(BarrelRecipe recipe) {
        List<EntryIngredient> inputs = new ArrayList<>();
        inputs.add(EntryIngredients.of(new ItemStack(recipe.fluid().getBucket(), 4)));
        for (Ingredient ingredient : recipe.ingredients()) {
            inputs.add(stacksOf(ingredient, 16));
        }
        return inputs;
    }

    private static EntryIngredient stacksOf(Ingredient ingredient, int count) {
        return EntryIngredients.ofItemStacks(ingredient.getValues().stream()
                .map(holder -> new ItemStack(holder, count))
                .toList());
    }

    private Identifier locationOrEmpty() {
        return getDisplayLocation().orElse(Identifier.withDefaultNamespace("air"));
    }

    public EntryIngredient getCarrier() {
        return carrier;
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
