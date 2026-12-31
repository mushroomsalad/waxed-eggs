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
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

@Mod(WaxBlocks.MOD)
public final class Init {
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS,WaxBlocks.MOD);
    private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS,WaxBlocks.MOD);
    public Init() {
        IEventBus modBus=net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register("waxed_sniffer_egg",WaxBlocks::createSniffer);
        BLOCKS.register("waxed_turtle_egg",WaxBlocks::createTurtle);
        ITEMS.register("waxed_sniffer_egg",WaxBlocks::createSnifferItem);
        ITEMS.register("waxed_turtle_egg",WaxBlocks::createTurtleItem);
        BLOCKS.register(modBus); ITEMS.register(modBus);
        modBus.addListener(this::addItems);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW,this::rightClick);
    }
    private void addItems(BuildCreativeModeTabContentsEvent e) {
        var natural=ResourceKey.create(Registries.CREATIVE_MODE_TAB,new ResourceLocation("minecraft","natural_blocks"));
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
