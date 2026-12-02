package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei;

import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category.ReiBarrelCategory;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category.ReiPressingTubCategory;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category.ReiShakerCategory;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.BarrelDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.PressingTubDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.ShakerDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.world.item.ItemStack;

@REIPluginClient
public class ModReiClientPlugin implements REIClientPlugin {
    /**
     * 隐藏物品：从 REI 列表中移除所有组件变体。
     * 仅靠 c:hidden_from_recipe_viewers 标签只能匹配默认组件，而创造模式物品栏里的鸡尾酒带有效果组件。
     * 本插件优先级（0）晚于 REI 默认插件（-100），此时条目已经注册完毕。
     */
    @Override
    public void registerEntries(EntryRegistry registry) {
        registry.removeEntryIf(stack -> stack.getValue() instanceof ItemStack item
                && item.getItem() == ModItems.SKELETON_SEED.get());
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new ReiBarrelCategory());
        registry.add(new ReiPressingTubCategory());
        registry.add(new ReiShakerCategory());

        registry.addWorkstations(BarrelDisplay.ID, EntryStacks.of(ModItems.BARREL.get()));
        registry.addWorkstations(PressingTubDisplay.ID, EntryStacks.of(ModItems.PRESSING_TUB.get()));
        registry.addWorkstations(ShakerDisplay.ID, EntryStacks.of(ModItems.SHAKER.get()));
    }
}
