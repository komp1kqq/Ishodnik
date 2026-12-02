package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.effect.Tipsy;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.container.ShakerRecipeInput;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModRecipes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.datamap.DrinkEffectResolver;
import com.github.ysbbbbbb.kaleidoscopetavern.item.BottleBlockItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 调酒规则：配方、鸡尾酒效果、特调鸡尾酒的效果合并与颜色混合。
 */
public final class Cocktails {
    private static final float MERGE_MULTIPLIER = 1.2F;
    private static final Map<String, Integer> COLORS = new LinkedHashMap<>();

    static {
        COLORS.put("black", 0x000000);
        COLORS.put("dark_blue", 0x0000AA);
        COLORS.put("dark_green", 0x00AA00);
        COLORS.put("dark_aqua", 0x00AAAA);
        COLORS.put("dark_red", 0xAA0000);
        COLORS.put("dark_purple", 0xAA00AA);
        COLORS.put("gold", 0xFFAA00);
        COLORS.put("gray", 0xAAAAAA);
        COLORS.put("dark_gray", 0x555555);
        COLORS.put("blue", 0x5555FF);
        COLORS.put("green", 0x55FF55);
        COLORS.put("aqua", 0x55FFFF);
        COLORS.put("red", 0xFF5555);
        COLORS.put("light_purple", 0xFF55FF);
        COLORS.put("yellow", 0xFFFF55);
        COLORS.put("white", 0xFFFFFF);
    }

    private record Effect(String id, int seconds, int amplifier) {
    }

    private static List<Effect> effectsOf(String name) {
        return switch (name) {
            case "allium_garden" -> List.of(new Effect("kaleidoscope_tavern:xp_drain", 1800, 0));
            case "bloody_mary" -> List.of(new Effect("kaleidoscope_tavern:bloody_mary", 1800, 0));
            case "brass_heart" -> List.of(new Effect("kaleidoscope_tavern:ardent_heat", 300, 0));
            case "depth_charge" -> List.of(new Effect("kaleidoscope_tavern:ardent_heat", 300, 0));
            case "emerald" -> List.of(new Effect("kaleidoscope_tavern:long_reach", 2700, 0));
            case "godfather" -> List.of(new Effect("kaleidoscope_tavern:zenith", 0, 0));
            case "grasshopper" -> List.of(new Effect("kaleidoscope_tavern:grass_stealth", 900, 0));
            case "mojito" -> List.of(new Effect("kaleidoscope_tavern:vision", 1800, 0));
            case "nether_special" -> List.of(new Effect("kaleidoscope_tavern:tomb_raider", 90, 0));
            case "screwdriver" -> List.of(new Effect("kaleidoscope_tavern:upside_down", 0, 0));
            case "sculk_special" -> List.of(new Effect("kaleidoscope_tavern:shriek_attack", 0, 0));
            case "white_lady" -> List.of(new Effect("kaleidoscope_tavern:high_heels", 3600, 0));
            case "margarita" -> List.of(
                    new Effect("minecraft:speed", 300, 1),
                    new Effect("minecraft:fire_resistance", 300, 0));
            case "green_fairy" -> List.of(
                    new Effect("kaleidoscope_tavern:vision", 900, 0),
                    new Effect("minecraft:night_vision", 900, 0),
                    new Effect("kaleidoscope_tavern:slightly_tipsy", 60, 0));
            case "end_sunset" -> List.of(
                    new Effect("kaleidoscope_tavern:long_reach", 600, 0),
                    new Effect("minecraft:slow_falling", 600, 0),
                    new Effect("minecraft:jump_boost", 600, 1));
            case "apple_punch" -> List.of(
                    new Effect("minecraft:regeneration", 60, 0),
                    new Effect("minecraft:absorption", 600, 1),
                    new Effect("minecraft:resistance", 300, 0));
            case "moss_wanderer" -> List.of(
                    new Effect("kaleidoscope_tavern:grass_stealth", 600, 0),
                    new Effect("minecraft:regeneration", 30, 0),
                    new Effect("kaleidoscope_tavern:slightly_tipsy", 90, 0));
            case "chocolate_milkshake" -> List.of(
                    new Effect("minecraft:haste", 180, 0),
                    new Effect("minecraft:speed", 90, 0));
            case "berry_milkshake" -> List.of(
                    new Effect("minecraft:regeneration", 20, 0),
                    new Effect("minecraft:jump_boost", 120, 0));
            case "honey_milkshake" -> List.of(
                    new Effect("minecraft:absorption", 120, 1),
                    new Effect("minecraft:resistance", 90, 0));
            case "skeleton_seed" -> List.of(
                    new Effect("minecraft:strength", 300, 1),
                    new Effect("minecraft:resistance", 300, 0),
                    new Effect("minecraft:night_vision", 300, 0));
            case "burning_duck" -> List.of(
                    new Effect("minecraft:fire_resistance", 180, 0),
                    new Effect("kaleidoscope_tavern:quacking", 60, 0));
            case "whiskey_cola" -> List.of(
                    new Effect("minecraft:strength", 180, 0),
                    new Effect("minecraft:speed", 180, 0),
                    new Effect("kaleidoscope_tavern:slightly_tipsy", 45, 0));
            case "gold_shower" -> List.of(
                    new Effect("minecraft:absorption", 180, 1),
                    new Effect("minecraft:luck", 300, 0),
                    new Effect("minecraft:haste", 180, 0),
                    new Effect("kaleidoscope_tavern:slightly_tipsy", 45, 0));
            case "love_not_for_sale" -> List.of(
                    new Effect("minecraft:health_boost", 300, 1),
                    new Effect("minecraft:regeneration", 45, 0),
                    new Effect("kaleidoscope_tavern:slightly_tipsy", 45, 0));
            case "mystery_cocktail" -> List.of(new Effect("kaleidoscope_tavern:slightly_tipsy", 180, 0));
            default -> List.of();
        };
    }

    private static boolean hasColor(ItemStack stack, String color) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, KaleidoscopeTavern.modLoc("cocktail_ingredient_" + color));
        return stack.is(tag);
    }

    /**
     * 原料对应的第一个颜色，没有则返回 -1
     */
    public static int colorOf(ItemStack stack) {
        for (Map.Entry<String, Integer> entry : COLORS.entrySet()) {
            if (hasColor(stack, entry.getKey())) {
                return entry.getValue();
            }
        }
        return -1;
    }

    /**
     * 原料对应的第一个颜色名称，没有则返回 null
     */
    public static String colorNameOf(ItemStack stack) {
        for (String name : COLORS.keySet()) {
            if (hasColor(stack, name)) {
                return name;
            }
        }
        return null;
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(KaleidoscopeTavern.modLoc(name));
    }

    /**
     * 创建带有默认效果的鸡尾酒
     */
    public static ItemStack create(Item cocktail) {
        return withDefaultEffects(new ItemStack(cocktail));
    }

    public static ItemStack withDefaultEffects(ItemStack stack) {
        List<MobEffectInstance> instances = defaultEffects(stack.getItem());
        if (!instances.isEmpty() && !stack.has(DataComponents.POTION_CONTENTS)) {
            stack.set(DataComponents.POTION_CONTENTS,
                    new PotionContents(Optional.empty(), Optional.empty(), instances, Optional.empty()));
        }
        return stack;
    }

    /**
     * 尚未移植的效果没有注册，会被自动跳过
     */
    public static List<MobEffectInstance> defaultEffects(Item cocktail) {
        String name = BuiltInRegistries.ITEM.getKey(cocktail).getPath();
        List<MobEffectInstance> result = new ArrayList<>();
        for (Effect effect : effectsOf(name)) {
            BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(effect.id())).ifPresent(holder ->
                    result.add(new MobEffectInstance(holder, Math.max(1, effect.seconds() * 20), effect.amplifier())));
        }
        return result;
    }

    public static ItemStack mystery() {
        return create(item("mystery_cocktail"));
    }

    /**
     * 按雪克杯配方调酒（有顺序要求的配方优先），没有匹配的配方则得到特调鸡尾酒
     */
    public static ItemStack craft(Level level, List<ItemStack> ingredients) {
        if (level instanceof ServerLevel serverLevel) {
            ShakerRecipeInput input = new ShakerRecipeInput(ingredients);
            Comparator<RecipeHolder<ShakerRecipe>> priority =
                    Comparator.<RecipeHolder<ShakerRecipe>, Boolean>comparing(holder -> !holder.value().ordered())
                            .thenComparing(holder -> holder.id().toString());
            Optional<RecipeHolder<ShakerRecipe>> found = serverLevel.recipeAccess().recipeMap()
                    .byType(ModRecipes.SHAKER_RECIPE.get()).stream()
                    .filter(holder -> holder.value().matches(input, level))
                    .min(priority);
            if (found.isPresent()) {
                return withDefaultEffects(found.get().value().assemble(input));
            }
        }
        return signature(level, ingredients);
    }

    public static ItemStack signature(Level level, List<ItemStack> ingredients) {
        List<MobEffectInstance> collected = new ArrayList<>();
        int red = 0;
        int green = 0;
        int blue = 0;
        int count = 0;
        for (ItemStack ingredient : ingredients) {
            int color = colorOf(ingredient);
            if (color >= 0) {
                red += color >> 16 & 0xFF;
                green += color >> 8 & 0xFF;
                blue += color & 0xFF;
                count++;
            }
            PotionContents potion = ingredient.get(DataComponents.POTION_CONTENTS);
            if (potion != null) {
                potion.getAllEffects().forEach(collected::add);
                continue;
            }
            int brewLevel = BottleBlockItem.getBrewLevel(ingredient);
            if (brewLevel > 0) {
                collected.addAll(DrinkEffectResolver.rollInstances(
                        DrinkEffectResolver.entriesFor(level.registryAccess(), ingredient, brewLevel),
                        level.getRandom()));
            }
        }

        // 同类效果合并时长并给予奖励，取最高等级
        Map<Object, MobEffectInstance> merged = new LinkedHashMap<>();
        Map<Object, Integer> durations = new LinkedHashMap<>();
        for (MobEffectInstance instance : collected) {
            Object key = instance.getEffect();
            durations.merge(key, instance.getDuration(), Integer::sum);
            MobEffectInstance old = merged.get(key);
            if (old == null || instance.getAmplifier() > old.getAmplifier()) {
                merged.put(key, instance);
            }
        }
        List<MobEffectInstance> effects = new ArrayList<>();
        merged.forEach((key, instance) -> {
            int duration = (int) (durations.get(key) * MERGE_MULTIPLIER);
            // 微醺时长不超过叠加上限
            if (Tipsy.isTipsy(instance)) {
                duration = Math.min(duration, Tipsy.MAX_DURATION);
            }
            effects.add(new MobEffectInstance(instance.getEffect(), duration, instance.getAmplifier()));
        });

        int mixed = count == 0 ? 0x5555FF : (red / count) << 16 | (green / count) << 8 | blue / count;
        ItemStack stack = new ItemStack(item("signature_cocktail"));
        stack.set(DataComponents.POTION_CONTENTS,
                new PotionContents(Optional.empty(), Optional.of(mixed), effects, Optional.empty()));
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(), List.of(0xFF000000 | mixed)));
        return stack;
    }

    private Cocktails() {
    }
}
