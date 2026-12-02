package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.ShakerDisplay;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class ReiShakerCategory implements DisplayCategory<ShakerDisplay> {
    private static final Identifier BG = KaleidoscopeTavern.modLoc("textures/gui/jei/shaker.png");

    public static final int WIDTH = 150;
    public static final int HEIGHT = 80;

    @Override
    public CategoryIdentifier<? extends ShakerDisplay> getCategoryIdentifier() {
        return ShakerDisplay.ID;
    }

    @Override
    public List<Widget> setupDisplay(ShakerDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        int startX = bounds.x;
        int startY = bounds.y;

        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createTexturedWidget(BG, startX, startY, 0, 0, WIDTH, HEIGHT));

        for (int i = 0; i < display.getInputEntries().size(); i++) {
            widgets.add(Widgets.createSlot(new Point(startX + 52, startY + 14 + 18 * i))
                    .entries(display.getInputEntries().get(i))
                    .markInput());
        }

        widgets.add(Widgets.createSlot(new Point(startX + 112, startY + 36))
                .entries(display.getOutputEntries().get(0))
                .disableBackground()
                .markOutput());

        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
            for (int i = 0; i < display.getColors().size(); i++) {
                int color = display.getColors().get(i);
                if (color != 0) {
                    graphics.fill(startX + 69, startY + 14 + 18 * i, startX + 74, startY + 30 + 18 * i, color);
                }
            }
            if (display.isOrdered()) {
                Font font = Minecraft.getInstance().font;
                FormattedCharSequence text = Component.translatable("jei.kaleidoscope_tavern.shaker.ordered").getVisualOrderText();
                graphics.text(font, text, startX + WIDTH - font.width(text) - 4, startY + 68, 0xFF555555, false);
            }
        }));

        return widgets;
    }

    @Override
    public int getDisplayWidth(ShakerDisplay display) {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.kaleidoscope_tavern.shaker");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ModItems.SHAKER.get());
    }
}
