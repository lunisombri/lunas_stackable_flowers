package lunas.stackable.flowers.mixin;

import lunas.stackable.flowers.blocks.StackableFlower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowerBlock.class)
public class FlowerBlockMixin implements StackableFlower, BonemealableBlock {

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void lunas$getShape(
            BlockState blockState,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context,
            CallbackInfoReturnable<VoxelShape> cir
    ) {
        if (!(blockState.getBlock() instanceof StackableFlower stackableFlower)) {
            return;
        }

        if (!stackableFlower.hasStacks(blockState)) {
            return;
        }

        cir.setReturnValue(getStackShape());
        cir.cancel();
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return !isBonemealException(state) && (canStackMore(state) || isSheared(state) || !isBonemealed(state));
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockState newState = state;
        if (isSheared(state)) {
            level.setBlock(pos, this.toggleIsSheared(state), 2);
            return;
        }

        if (!isBonemealed(state)) {
            newState = this.toggleIsBonemealed(state);
        }

        if (canStackMore(state)) {
            newState = this.increaseStack(newState);
        }

        level.setBlock(pos, newState, 2);
    }
}
