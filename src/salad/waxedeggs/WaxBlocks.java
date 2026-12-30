package salad.waxedeggs;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import java.util.Optional;

public final class WaxBlocks {
    public static Block SNIFFER, TURTLE;
    public static Item SNIFFER_ITEM, TURTLE_ITEM;
    private static final String MOD = "salad_waxed_eggs";
    private WaxBlocks() {}
    public static void register() {
        SNIFFER = registerBlock("waxed_sniffer_egg", Blocks.SNIFFER_EGG, true);
        TURTLE = registerBlock("waxed_turtle_egg", Blocks.TURTLE_EGG, false);
        SNIFFER_ITEM = registerItem("waxed_sniffer_egg", SNIFFER);
        TURTLE_ITEM = registerItem("waxed_turtle_egg", TURTLE);
    }
    private static Block registerBlock(String id, Block original, boolean sniffer) {
        Identifier name = Identifier.fromNamespaceAndPath(MOD,id);
        var key = ResourceKey.create(Registries.BLOCK, name);
        var loot = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(MOD,"blocks/"+id));
        var properties = BlockBehaviour.Properties.ofFullCopy(original)
            .setId(key).overrideLootTable(Optional.of(loot))
            .overrideDescription("block."+MOD+"."+id);
        Block block = sniffer ? new FixedSniffer(properties) : new TurtleEggBlock(properties);
        Registry.register(BuiltInRegistries.BLOCK, key, block);
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            Block.BLOCK_STATE_REGISTRY.add(state);
            state.initCache();
        }
        return block;
    }
    private static Item registerItem(String id, Block block) {
        var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD,id));
        BlockItem item = new BlockItem(block,new Item.Properties().setId(key).useBlockDescriptionPrefix()
            .rarity(block == SNIFFER ? Rarity.UNCOMMON : Rarity.COMMON));
        Registry.register(BuiltInRegistries.ITEM,key,item);
        item.registerBlocks(Item.BY_BLOCK,item);
        return item;
    }
    private static final class FixedSniffer extends SnifferEggBlock {
        FixedSniffer(BlockBehaviour.Properties p) { super(p); }
        @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
            // Waxed decoration has no hatching timer. Scraping replaces it with a vanilla egg, which restarts its timer.
        }
    }
    public static boolean isWaxBlock(BlockState state) {
        return state.getBlock()==SNIFFER || state.getBlock()==TURTLE;
    }
    public static BlockState convert(BlockState source, boolean wax) {
        boolean sniffer = source.is(Blocks.SNIFFER_EGG) || source.getBlock()==SNIFFER;
        Block target = sniffer ? (wax ? SNIFFER : Blocks.SNIFFER_EGG) : (wax ? TURTLE : Blocks.TURTLE_EGG);
        if (sniffer) return target.defaultBlockState().setValue(SnifferEggBlock.HATCH,source.getValue(SnifferEggBlock.HATCH));
        return target.defaultBlockState().setValue(TurtleEggBlock.HATCH,source.getValue(TurtleEggBlock.HATCH))
            .setValue(TurtleEggBlock.EGGS,source.getValue(TurtleEggBlock.EGGS));
    }
}
