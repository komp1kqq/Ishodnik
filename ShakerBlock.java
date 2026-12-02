package com.github.ysbbbbbb.kaleidoscopetavern.mixology;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopetavern.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopetavern.item.JuiceItem;
import com.github.ysbbbbbb.kaleidoscopetavern.item.BottleBlockItem;
import com.github.ysbbbbbb.kaleidoscopetavern.item.IHasContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 放置后的雪克杯：手持原料右键加入，空手右键收回。
 */
public class ShakerBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);

    public ShakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                       Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker)) {
            return InteractionResult.PASS;
        }
        if (stack.isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack item = toItem(shaker);
                level.removeBlock(pos, false);
                player.getInventory().placeItemBackInInventory(item);
                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(TagMod.COCKTAIL_INGREDIENT)) {
            if (!level.isClientSide()) {
                addIngredient(level, pos, player, shaker, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void addIngredient(Level level, BlockPos pos, Player player, ShakerBlockEntity shaker, ItemStack stack) {
        ShakerData data = shaker.getData();
        if (data.isFull() || data.hasResult()) {
            return;
        }
        // 酒类原料需要达到优质品质
        if (stack.getItem() instanceof BottleBlockItem && !(stack.getItem() instanceof JuiceItem)
                && BottleBlockItem.getBrewLevel(stack) < 4) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(
                        Component.translatable("message.kaleidoscope_tavern.shaker.brew_level_too_low")));
            }
            return;
        }
        ItemStack container = ItemStack.EMPTY;
        if (stack.getItem() instanceof IHasContainer hasContainer) {
            container = new ItemStack(hasContainer.getContainerItem());
        } else if (stack.getItem() instanceof PotionItem || stack.is(Items.HONEY_BOTTLE)) {
            container = new ItemStack(Items.GLASS_BOTTLE);
        } else if (stack.is(Items.MILK_BUCKET)) {
            container = new ItemStack(Items.BUCKET);
        }
        SoundEvent sound = container.isEmpty() ? SoundEvents.ITEM_FRAME_ADD_ITEM : SoundEvents.BOTTLE_EMPTY;

        shaker.setData(data.withIngredient(stack));
        stack.shrink(1);
        if (!container.isEmpty()) {
            player.getInventory().placeItemBackInInventory(container);
        }
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.75F, 1.0F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
                    pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, 8, 0.2, 0.3, 0.2, 0);
        }
    }

    private static ItemStack toItem(ShakerBlockEntity shaker) {
        ItemStack stack = new ItemStack(ModItems.SHAKER.get());
        ShakerItem.setData(stack, shaker.getData());
        return stack;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof ShakerBlockEntity shaker) {
            shaker.setData(ShakerItem.getData(stack));
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShakerBlockEntity shaker) {
            return List.of(toItem(shaker));
        }
        return List.of(new ItemStack(ModItems.SHAKER.get()));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShakerBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
