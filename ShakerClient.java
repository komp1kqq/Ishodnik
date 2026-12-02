package com.github.ysbbbbbb.kaleidoscopetavern.mixology.client;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopetavern.mixology.ClearShakerPayload;
import com.github.ysbbbbbb.kaleidoscopetavern.mixology.Cocktails;
import com.github.ysbbbbbb.kaleidoscopetavern.mixology.ShakerBlockEntity;
import com.github.ysbbbbbb.kaleidoscopetavern.mixology.ShakerItem;
import com.github.ysbbbbbb.kaleidoscopetavern.network.NetworkHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 摇酒进度条、雪克杯内容提示、左键清空
 */
@EventBusSubscriber(modid = KaleidoscopeTavern.MOD_ID, value = Dist.CLIENT)
public class ShakerClient {
    private static final Identifier BAR = KaleidoscopeTavern.modLoc("textures/gui/shaker.png");
    private static final Identifier ICON = KaleidoscopeTavern.modLoc("shaker_rhombus");

    @SubscribeEvent
    public static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, KaleidoscopeTavern.modLoc("shaker_overlay"),
                (graphics, delta) -> draw(graphics, delta));
    }

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(ModItems.SHAKER.get()) && !ShakerItem.getData(stack).isEmpty()) {
            NetworkHandler.sendToServer(new ClearShakerPayload());
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        int centerX = graphics.guiWidth() / 2;
        int centerY = graphics.guiHeight() / 2;

        if (player.getUseItemRemainingTicks() > 0 && player.getUseItem().is(ModItems.SHAKER.get())) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, BAR, centerX - 91, centerY + 32, 0, 0, 181, 17, 256, 256);
            int offset = Math.round((player.getTicksUsingItem() + delta.getGameTimeDeltaPartialTick(false)) * 1.5F);
            graphics.blit(RenderPipelines.GUI_TEXTURED, BAR, centerX - 91 + offset, centerY + 26, 181, 0, 11, 13, 256, 256);
        }

        if (minecraft.hitResult instanceof BlockHitResult hit
                && player.level().getBlockEntity(hit.getBlockPos()) instanceof ShakerBlockEntity shaker) {
            int x = centerX - 28;
            int y = centerY + 26;
            for (ItemStack stack : shaker.getData().ingredients()) {
                int color = Cocktails.colorOf(stack);
                if (color < 0) {
                    graphics.fakeItem(stack, x, y);
                } else {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ICON, x, y + 6, 16, 16, 0xFF000000 | color);
                }
                x += 20;
            }
        }
    }
}
