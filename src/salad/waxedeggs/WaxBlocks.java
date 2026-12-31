package salad.waxedeggs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class WaxBlocks {
    public static final String MOD = "salad_waxed_eggs";
    public static Block SNIFFER, TURTLE;
    public static Item SNIFFER_ITEM, TURTLE_ITEM;
    private WaxBlocks() {}
    public static Block createSniffer() {
        return SNIFFER = new FixedSniffer(BlockBehaviour.Properties.ofFullCopy(Blocks.SNIFFER_EGG));
    }
    public static Block createTurtle() {
        return TURTLE = new FixedTurtle(BlockBehaviour.Properties.ofFullCopy(Blocks.TURTLE_EGG));
    }
    public static Item createSnifferItem() {
        return SNIFFER_ITEM = new BlockItem(SNIFFER, new Item.Properties().rarity(Rarity.COMMON));
    }
    public static Item createTurtleItem() {
        return TURTLE_ITEM = new BlockItem(TURTLE, new Item.Properties().rarity(Rarity.COMMON));
    }
    public static boolean isWaxBlock(BlockState s) { return s.getBlock()==SNIFFER || s.getBlock()==TURTLE; }
    public static boolean isEgg(BlockState s) { return s.is(Blocks.SNIFFER_EGG) || s.is(Blocks.TURTLE_EGG) || isWaxBlock(s); }
    public static BlockState convert(BlockState source, boolean wax) {
        boolean sniffer = source.is(Blocks.SNIFFER_EGG) || source.getBlock()==SNIFFER;
        Block target = sniffer ? (wax ? SNIFFER : Blocks.SNIFFER_EGG) : (wax ? TURTLE : Blocks.TURTLE_EGG);
        if (sniffer) return target.defaultBlockState().setValue(SnifferEggBlock.HATCH,source.getValue(SnifferEggBlock.HATCH));
        return target.defaultBlockState().setValue(TurtleEggBlock.HATCH,source.getValue(TurtleEggBlock.HATCH))
            .setValue(TurtleEggBlock.EGGS,source.getValue(TurtleEggBlock.EGGS));
    }
    public static final class FixedSniffer extends SnifferEggBlock {
        public FixedSniffer(BlockBehaviour.Properties p) { super(p); }
        // Native decorative block never starts a timer, nor advances any scheduled tick.
        @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {}
        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {}
    }
    public static final class FixedTurtle extends TurtleEggBlock {
        public FixedTurtle(BlockBehaviour.Properties p) { super(p); }
        // The original turtle block's deliberate mining, stacking, hitbox and sound behavior remain inherited.
        @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {}
        @Override public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {}
        @Override public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
            // Same normal fall damage as Block.fallOn, without TurtleEggBlock's incidental trample.
            entity.causeFallDamage(distance,1.0f,level.damageSources().fall());
        }
    }
}
