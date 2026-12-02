package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.BarrelDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.PressingTubDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.ShakerDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.BarrelRecipe;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.PressingTubRecipe;
import com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModRecipes;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.forge.REIPluginCommon;

@REIPluginCommon
public class ModReiCommonPlugin implements REICommonPlugin {
    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(KaleidoscopeTavern.modLoc("plugin/barrel"), BarrelDisplay.SERIALIZER);
        registry.register(KaleidoscopeTavern.modLoc("plugin/pressing_tub"), PressingTubDisplay.SERIALIZER);
        registry.register(KaleidoscopeTavern.modLoc("plugin/shaker"), ShakerDisplay.SERIALIZER);
    }

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(BarrelRecipe.class)
                .filterType(ModRecipes.BARREL_RECIPE.get())
                .fill(BarrelDisplay::new);
        registry.beginRecipeFiller(PressingTubRecipe.class)
                .filterType(ModRecipes.PRESSING_TUB_RECIPE.get())
                .fill(PressingTubDisplay::new);
        // 隐藏配方不展示
        registry.beginRecipeFiller(ShakerRecipe.class)
                .filterType(ModRecipes.SHAKER_RECIPE.get())
                .filter(holder -> !holder.value().hidden())
                .fill(ShakerDisplay::new);
    }
}
