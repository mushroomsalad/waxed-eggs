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
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/** Both native egg variants participate in the same server-authoritative wax/scrape interaction. */
public final class WaxedEggs {
    private WaxedEggs() {}
    public static InteractionResult use(ItemStack stack, UseOnContext ctx) {
        var p=ctx.getPlayer(); var level=ctx.getLevel(); var pos=ctx.getClickedPos();
        if (p==null || p.isSpectator() || !p.mayBuild() || !level.mayInteract(p,pos)) return InteractionResult.PASS;
        BlockState state=level.getBlockState(pos);
        if (!WaxBlocks.isEgg(state)) return InteractionResult.PASS;
        boolean wax=WaxBlocks.isWaxBlock(state);
        boolean apply=stack.is(Items.HONEYCOMB) && !wax;
        boolean scrape=stack.is(ItemTags.AXES) && wax;
        if (!apply && !scrape) return InteractionResult.PASS;
        // Acknowledge a matching client interaction without predicting a block change or inventory mutation.
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!server.setBlockAndUpdate(pos,WaxBlocks.convert(state,apply))) return InteractionResult.PASS;
        if (apply) {
            if (!p.getAbilities().instabuild) stack.shrink(1);
            server.levelEvent(null,LevelEvent.PARTICLES_AND_SOUND_WAX_ON,pos,0);
        } else {
            stack.hurtAndBreak(1,p,net.minecraft.world.entity.LivingEntity.getSlotForHand(ctx.getHand()));
            server.levelEvent(null,LevelEvent.PARTICLES_WAX_OFF,pos,0);
            server.playSound(null,pos,SoundEvents.AXE_WAX_OFF,SoundSource.BLOCKS,1f,1f);
        }
        return InteractionResult.SUCCESS;
    }
}
