package salad.waxedeggs.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import salad.waxedeggs.WaxBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import salad.waxedeggs.WaxData;
import salad.waxedeggs.WaxedEggs;

@Mixin(ItemStack.class)
abstract class Interactions {
    // The original ItemStack method retains stats and vanilla successful-interaction handling.
    @Redirect(method = "useOn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/Item;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult saladWaxUse(Item item, UseOnContext context) {
        InteractionResult result = WaxedEggs.use((ItemStack)(Object)this, context);
        return result != null ? result : item.useOn(context);
    }
}

@Mixin(SnifferEggBlock.class)
abstract class SnifferHatching {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void saladFreeze(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (WaxedEggs.isWaxed(level, pos)) {
            if (!WaxBlocks.isWaxBlock(state)) WaxedEggs.scheduleSniffer(level, pos);
            ci.cancel();
        }
    }
}

@Mixin(TurtleEggBlock.class)
abstract class TurtleHatching {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void saladFreeze(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (WaxedEggs.isWaxed(level, pos)) ci.cancel();
    }

    // Decoration should survive incidental walking/jumping, but deliberate breaking stays vanilla.
    @Inject(method = "destroyEgg", at = @At("HEAD"), cancellable = true)
    private void saladProtectFromTrampling(Level level, BlockState state, BlockPos pos, Entity entity, int chance, CallbackInfo ci) {
        if (level instanceof ServerLevel server && WaxedEggs.isWaxed(server, pos)) ci.cancel();
    }
}

@Mixin(LevelChunk.class)
abstract class Cleanup {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void saladClearWax(BlockPos pos, BlockState replacement, int flags, CallbackInfoReturnable<BlockState> ci) {
        BlockState old = ci.getReturnValue();
        if (old == null || !WaxedEggs.isEgg(old) || old.getBlock() == replacement.getBlock()) return;
        var level = ((LevelChunk)(Object)this).getLevel();
        if (level instanceof ServerLevel server) {
            WaxData data = WaxData.existing(server);
            if (data != null) data.scrape(pos);
        }
    }
}


@Mixin(BuiltinRegistryBuilder.class)
abstract class Registration {
    @Inject(method = "createContents", at = @At("RETURN"))
    private void saladRegister(CallbackInfo ci) { if (WaxBlocks.SNIFFER == null) WaxBlocks.register(); }
}

@Mixin(RemoveBlockGoal.class)
abstract class ZombieProtection {
    // The zombie egg-stomping AI directly removes blocks rather than using TurtleEggBlock.destroyEgg.
    @Inject(method = "isValidTarget", at = @At("HEAD"), cancellable = true)
    private void saladSkipLegacyWax(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        if (level instanceof ServerLevel server && server.hasChunkAt(pos) &&
            server.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.TURTLE_EGG) &&
            WaxedEggs.isWaxed(server,pos)) ci.setReturnValue(false);
    }
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean saladProtectLegacyWax(Level level, BlockPos pos, boolean moved) {
        if (level instanceof ServerLevel server && server.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.TURTLE_EGG)
            && WaxedEggs.isWaxed(server,pos)) return false;
        return level.removeBlock(pos,moved);
    }
}

