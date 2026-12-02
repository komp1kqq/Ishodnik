package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.BarrelDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ReiBarrelCategory implements DisplayCategory<BarrelDisplay> {
    private static final Identifier BG = KaleidoscopeTavern.modLoc("textures/gui/jei/barrel.png");

    public static final int WIDTH = 180;
    public static final int HEIGHT = 150;

    @Override
    public CategoryIdentifier<? extends BarrelDisplay> getCategoryIdentifier() {
        return BarrelDisplay.ID;
    }

    @Override
    public List<Widget> setupDisplay(BarrelDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        int startX = bounds.x;
        int startY = bounds.y;

        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createTexturedWidget(BG, startX, startY, 0, 0, WIDTH, HEIGHT));

        for (int i = 0; i < display.getInputEntries().size(); i++) {
            // 第一项是流体桶，位置单独偏左
            int x = i == 0 ? 10 : 30 + (i - 1) * 18;
            widgets.add(Widgets.createSlot(new Point(startX + x, startY + 9))
                    .entries(display.getInputEntries().get(i))
                    .markInput());
        }

        widgets.add(Widgets.createSlot(new Point(startX + 84, startY + 117))
                .entries(display.getCarrier())
                .disableBackground()
                .markInput());

        widgets.add(Widgets.createSlot(new Point(startX + 152, startY + 86))
                .entries(display.getOutputEntries().get(0))
                .disableBackground()
                .markOutput());

        return widgets;
    }

    @Override
    public int getDisplayWidth(BarrelDisplay display) {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("item.kaleidoscope_tavern.barrel");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ModItems.BARREL.get());
    }
}
