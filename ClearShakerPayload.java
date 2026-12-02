package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.KaleidoscopeTavern;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 左键空气时清空手中的雪克杯
 */
public record ClearShakerPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClearShakerPayload> TYPE =
            new CustomPacketPayload.Type<>(KaleidoscopeTavern.modLoc("clear_shaker"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClearShakerPayload> STREAM_CODEC =
            StreamCodec.unit(new ClearShakerPayload());

    public static void handle(ClearShakerPayload message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.is(ModItems.SHAKER.get()) && !ShakerItem.getData(stack).isEmpty()) {
                ShakerItem.setData(stack, ShakerData.EMPTY);
                player.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY,
                        SoundSource.PLAYERS, 0.75F, 1.0F);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
