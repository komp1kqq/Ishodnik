package com.github.ysbbbbbb.kaleidoscopetavern.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 灭火器：右键（可按住）向准星方向喷射，扑灭火焰方块与着火的生物。
 * Fire extinguisher: sprays along the look direction and puts out fire blocks and burning entities.
 */
public class FireExtinguisherItem extends Item {
    /** 喷射距离 / spray range in blocks */
    private static final int RANGE = 7;

    public FireExtinguisherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            spray(serverLevel, player);
            player.getItemInHand(hand).hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    private static void spray(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();

        // 脚下周围也要扑灭 / also clear the fire around the user's feet
        Set<BlockPos> targets = new HashSet<>();
        collect(targets, player.blockPosition(), 1);
        for (int step = 1; step <= RANGE; step++) {
            collect(targets, BlockPos.containing(eye.add(look.scale(step))), 1);
        }

        int extinguished = 0;
        for (BlockPos pos : targets) {
            if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock) {
                level.removeBlock(pos, false);
                level.sendParticles(ParticleTypes.CLOUD,
                        pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 4, 0.25, 0.15, 0.25, 0.01);
                extinguished++;
            }
        }

        // 熄灭自己和喷射范围内的生物 / put out the user and the entities caught in the spray
        player.clearFire();
        Vec3 end = eye.add(look.scale(RANGE));
        AABB area = new AABB(eye, end).inflate(1.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isOnFire())) {
            target.clearFire();
        }

        // 干粉喷雾 / the spray itself
        for (int i = 2; i <= RANGE * 2; i++) {
            Vec3 point = eye.add(look.scale(i * 0.5)).add(0, -0.25, 0);
            double spread = 0.03 * i;
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 3, spread, spread, spread, 0.02);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS,
                extinguished > 0 ? 1.0F : 0.5F, 0.8F + level.getRandom().nextFloat() * 0.4F);
    }

    private static void collect(Set<BlockPos> targets, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -2, -radius), center.offset(radius, 1, radius))) {
            targets.add(pos.immutable());
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.kaleidoscope_tavern.fire_extinguisher").withStyle(ChatFormatting.GRAY));
    }
}
