package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModDataComponents;
import com.github.ysbbbbbb.kaleidoscopetavern.init.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * 手持雪克杯：长按右键摇酒，松手时机决定成品；对准空鸡尾酒杯右键倒出。
 */
public class ShakerItem extends BlockItem {
    private static final int MIN_TICKS = 19;
    private static final int SIGNATURE_TICKS = 69;
    private static final int RECIPE_TICKS = 89;
    private static final int OVERSHAKEN_TICKS = 99;
    private static final int MAX_TICKS = 110;

    public ShakerItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ShakerData getData(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SHAKER_DATA.get(), ShakerData.EMPTY);
    }

    public static void setData(ItemStack stack, ShakerData data) {
        if (data.isEmpty()) {
            stack.remove(ModDataComponents.SHAKER_DATA.get());
        } else {
            stack.set(ModDataComponents.SHAKER_DATA.get(), data);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        BlockState clicked = level.getBlockState(pos);
        ShakerData data = getData(stack);
        if (data.hasResult() && clicked.is(ModBlocks.EMPTY_GLASSWARE.get())) {
            if (!level.isClientSide()) {
                pour(level, pos, clicked, stack, data.result());
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    private static void pour(Level level, BlockPos pos, BlockState glass, ItemStack shaker, ItemStack result) {
        if (!(result.getItem() instanceof BlockItem cocktail)) {
            return;
        }
        BlockState state = cocktail.getBlock().defaultBlockState()
                .setValue(GlassBlock.ROTATION, glass.getValue(GlassBlock.ROTATION))
                .setValue(GlassBlock.WATERLOGGED, glass.getValue(GlassBlock.WATERLOGGED));
        level.setBlockAndUpdate(pos, state);
        if (level.getBlockEntity(pos) instanceof GlassBlockEntity be) {
            be.setStack(result.copy());
        }
        setData(shaker, ShakerData.EMPTY);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
                    pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 20, 0.1, 0.1, 0.1, 0.05);
            serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ShakerData data = getData(player.getItemInHand(hand));
        if (data.hasResult() || data.ingredients().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!data.isFull()) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(
                        Component.translatable("message.kaleidoscope_tavern.shaker.amount_too_low")));
            }
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration % 10 == 0) {
            entity.playSound(ModSounds.SHAKER_SHAKING.get(),
                    level.getRandom().nextFloat() * 0.2F + 0.75F,
                    level.getRandom().nextFloat() * 0.2F + 0.8F);
        }
        if (entity.getTicksUsingItem() > MAX_TICKS) {
            entity.releaseUsingItem();
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int time = this.getUseDuration(stack, entity) - timeLeft;
        ShakerData data = getData(stack);
        if (time < MIN_TICKS || data.hasResult() || !data.isFull()) {
            return false;
        }
        if (!level.isClientSide()) {
            ItemStack result;
            if (time < SIGNATURE_TICKS || time >= OVERSHAKEN_TICKS) {
                result = Cocktails.mystery();
            } else if (time < RECIPE_TICKS) {
                result = Cocktails.signature(level, data.ingredients());
            } else {
                result = Cocktails.craft(level, data.ingredients());
            }
            setData(stack, new ShakerData(data.ingredients(), result));
        }
        entity.playSound(ModSounds.SHAKER_END.get(), 1.0F, 1.0F);
        return true;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        ShakerData data = getData(stack);
        if (data.hasResult()) {
            tooltip.accept(line(data.result(), -1));
        } else {
            data.ingredients().forEach(ingredient -> tooltip.accept(line(ingredient, Cocktails.colorOf(ingredient))));
        }
    }

    private static Component line(ItemStack stack, int color) {
        var name = stack.getHoverName().copy();
        if (color >= 0) {
            name.withColor(color);
        } else {
            name.withStyle(ChatFormatting.GRAY);
        }
        return Component.literal("▶ ").withStyle(ChatFormatting.GRAY).append(name);
    }
}
