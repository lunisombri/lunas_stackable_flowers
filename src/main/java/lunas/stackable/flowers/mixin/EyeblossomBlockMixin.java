package lunas.stackable.flowers.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import lunas.stackable.flowers.blocks.StackableFlower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.EyeblossomBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EyeblossomBlock.class)
public class EyeblossomBlockMixin {
    @Redirect(
            method = "tryChangingState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean lunas$redirectSetBlock(
            ServerLevel level,
            BlockPos pos,
            BlockState newState,
            @Local(argsOnly = true, name = "state") BlockState state
    ) {
        if (state.getBlock() instanceof StackableFlower) {
            newState = StackableFlower.cloneBlockState(state, newState);
        }

        return level.setBlockAndUpdate(pos, newState);
    }
}
