package salad.waxedeggs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(WaxBlocks.MOD)
public final class Init {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,WaxBlocks.MOD);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(Registries.ITEM,WaxBlocks.MOD);
    public Init(IEventBus modBus) {
        BLOCKS.register("waxed_sniffer_egg",WaxBlocks::createSniffer);
        BLOCKS.register("waxed_turtle_egg",WaxBlocks::createTurtle);
        ITEMS.register("waxed_sniffer_egg",WaxBlocks::createSnifferItem);
        ITEMS.register("waxed_turtle_egg",WaxBlocks::createTurtleItem);
        BLOCKS.register(modBus); ITEMS.register(modBus);
        modBus.addListener(this::addItems);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW,this::rightClick);
    }
    private void addItems(BuildCreativeModeTabContentsEvent e) {
        var natural=ResourceKey.create(Registries.CREATIVE_MODE_TAB,ResourceLocation.withDefaultNamespace("natural_blocks"));
        if (!e.getTabKey().equals(natural))return;
        e.accept(WaxBlocks.SNIFFER_ITEM);
        e.accept(WaxBlocks.TURTLE_ITEM);
    }
    private void rightClick(PlayerInteractEvent.RightClickBlock e) {
        if(e.isCanceled())return;
        var result=WaxedEggs.use(e.getItemStack(),new UseOnContext(e.getEntity(),e.getHand(),e.getHitVec()));
        if(result!=InteractionResult.PASS){e.setCancellationResult(result);e.setCanceled(true);}
    }
}
