package salad.waxedeggs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class WaxedEggs {
    private WaxedEggs() {}
    public static boolean isEgg(BlockState state) {
        return state.is(Blocks.SNIFFER_EGG) || state.is(Blocks.TURTLE_EGG) || WaxBlocks.isWaxBlock(state);
    }
    public static boolean isWaxed(ServerLevel level, BlockPos pos) {
        if (WaxBlocks.isWaxBlock(level.getBlockState(pos))) return true;
        WaxData data = WaxData.existing(level);
        return data != null && data.has(pos);
    }
    /** Preserve a vanilla scheduled tick even if the mod is later uninstalled. */
    public static void scheduleSniffer(ServerLevel level, BlockPos pos) {
        int stageTicks = SnifferEggBlock.hatchBoost(level, pos) ? 4000 : 8000;
        level.scheduleTick(pos, Blocks.SNIFFER_EGG, stageTicks + level.getRandom().nextInt(300));
    }
    /** Runs only after vanilla ItemStack has checked adventure-mode restrictions. */
    public static InteractionResult use(ItemStack stack, UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return null;
        var player = context.getPlayer();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        if (player == null || player.isSpectator() || !player.mayBuild()
            || !level.mayInteract(player, pos) || !isEgg(state)) return null;
        if (stack.is(Items.HONEYCOMB)) {
            if (WaxBlocks.isWaxBlock(state)) return null;
            boolean legacy = isWaxed(level,pos);
            if (!level.setBlockAndUpdate(pos, WaxBlocks.convert(state,true))) return null;
            // Convert legacy beta.1 wax without consuming an extra honeycomb.
            if (!legacy) stack.consume(1, player);
            level.levelEvent(null, LevelEvent.PARTICLES_WAX_ON, pos, 0);
            level.playSound(null, pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5,
                SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1f, 1f);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (stack.is(ItemTags.AXES)) {
            if (!isWaxed(level,pos)) return null;
            if (WaxBlocks.isWaxBlock(state)) {
                if (!level.setBlockAndUpdate(pos, WaxBlocks.convert(state,false))) return null;
            } else {
                var data = WaxData.existing(level);
                if (data == null || !data.scrape(pos)) return null;
                if (state.is(Blocks.SNIFFER_EGG)) scheduleSniffer(level,pos);
            }
            stack.hurtAndBreak(1, player, context.getHand());
            level.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
            level.playSound(null, pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5,
                SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1f, 1f);
            return InteractionResult.SUCCESS_SERVER;
        }
        return null;
    }
}
