package net.gasharaujo.justgashloot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Grey while idle, ominous blue and soul flames only while actually working. */
public final class TrialBlock extends LootBlock {
    public static final BooleanProperty OPERATING = BooleanProperty.create("operating");
    public TrialBlock(Properties properties) { super(properties); registerDefaultState(stateDefinition.any().setValue(OPERATING, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(OPERATING); }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OPERATING)) return;
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + .5 + (random.nextDouble() - .5) * 1.1;
            double z = pos.getZ() + .5 + (random.nextDouble() - .5) * 1.1;
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, pos.getY() + .3 + random.nextDouble() * .7, z, 0, .015, 0);
        }
    }
}
