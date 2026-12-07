package com.example.simine;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Рунный стол - древний каменный полноценный блок с зелёным свечением.
 * ПКМ открывает интерфейс улучшения предметов рунами.
 */
public class RuneTableBlock extends Block {

    public static final MapCodec<RuneTableBlock> CODEC = simpleCodec(RuneTableBlock::new);

    public RuneTableBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new RuneTableMenu(id, inventory, ContainerLevelAccess.create(level, pos), false),
                Component.translatable("container.simine.rune_table")));
        return InteractionResult.CONSUME;
    }

    /** Зелёные искорки над столом. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + 1.0 + random.nextDouble() * 0.4,
                    pos.getZ() + random.nextDouble(),
                    0.0, 0.02, 0.0);
        }
    }
}
