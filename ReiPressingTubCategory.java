package com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.category;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.compat.rei.display.PressingTubDisplay;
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

public class ReiPressingTubCategory implements DisplayCategory<PressingTubDisplay> {
    private static final Identifier BG = KaleidoscopeTavern.modLoc("textures/gui/jei/pressing_tub.png");

    public static final int WIDTH = 155;
    public static final int HEIGHT = 54;

    @Override
    public CategoryIdentifier<? extends PressingTubDisplay> getCategoryIdentifier() {
        return PressingTubDisplay.ID;
    }

    @Override
    public List<Widget> setupDisplay(PressingTubDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        int startX = bounds.x;
        int startY = bounds.y;

        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createTexturedWidget(BG, startX, startY, 0, 0, WIDTH, HEIGHT));

        widgets.add(Widgets.createSlot(new Point(startX + 32, startY + 13))
                .entries(display.getInputEntries().get(0))
                .disableBackground()
                .markInput());

        widgets.add(Widgets.createSlot(new Point(startX + 128, startY + 18))
                .entries(display.getOutputEntries().get(0))
                .disableBackground()
                .markOutput());

        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
            Font font = Minecraft.getInstance().font;
            FormattedCharSequence text = Component.translatable(
                    "jei.kaleidoscope_tavern.pressing_tub.need_press_count", display.getPressCount()).getVisualOrderText();
            graphics.text(font, text, startX + WIDTH - font.width(text) - 5, startY + 42, 0xFF555555, false);
        }));

        return widgets;
    }

    @Override
    public int getDisplayWidth(PressingTubDisplay display) {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("item.kaleidoscope_tavern.pressing_tub");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ModItems.PRESSING_TUB.get());
    }
}
