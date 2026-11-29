package lunas.stackable.flowers;

import lunas.stackable.flowers.blocks.StackableFlower;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public final class ToolInteractions {
    private ToolInteractions() {}

    public static void register() {
        UseBlockCallback.EVENT.register(ToolInteractions::onUseBlock);
    }

    private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;

        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StackableFlower flower)) return InteractionResult.PASS;

        ItemStack stack = player.getItemInHand(hand);
        boolean hoe = stack.is(ItemTags.HOES);
        boolean shovel = stack.is(ItemTags.SHOVELS);
//        boolean shears = stack.is(ItemTags.SHEARS);
        boolean shears = false;
        if (!hoe && !shovel && !shears) return InteractionResult.PASS;

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockState next;
        SoundEvent sound;

        if (shears) {
            if (flower.isSheared(state)) return InteractionResult.PASS;
            next = flower.toggleIsSheared(state);
            sound = SoundEvents.GROWING_PLANT_CROP;
        } else if (shovel) {
            if (!flower.hasStacks(state)) return InteractionResult.PASS;
            next = flower.decreaseStack(state, level, pos);
            sound = SoundEvents.SHOVEL_FLATTEN.value();
        } else {
            BlockState base = flower.isBonemealed(state) ? flower.toggleIsBonemealed(state) : state;
            next = flower.updateDirection(base, player.getDirection());
            sound = SoundEvents.HOE_TILL.value();
        }

        level.setBlock(pos, next, 3);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, next));

        if (shears && player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
        }
        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());

        return InteractionResult.SUCCESS;
    }
}