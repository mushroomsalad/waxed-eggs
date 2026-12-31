package salad.waxedeggs;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
public final class Init implements ModInitializer {
    @Override public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(WaxBlocks.MOD,"waxed_sniffer_egg"), WaxBlocks.createSniffer());
        Registry.register(BuiltInRegistries.BLOCK, ResourceLocation.fromNamespaceAndPath(WaxBlocks.MOD,"waxed_turtle_egg"), WaxBlocks.createTurtle());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(WaxBlocks.MOD,"waxed_sniffer_egg"), WaxBlocks.createSnifferItem());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(WaxBlocks.MOD,"waxed_turtle_egg"), WaxBlocks.createTurtleItem());
        // Fabric registry sync automatically registers block-state ids when registries finish.
        UseBlockCallback.EVENT.register((p,l,h,hit)->WaxedEggs.use(p.getItemInHand(h),new UseOnContext(p,h,hit)));
        var natural=ResourceKey.create(Registries.CREATIVE_MODE_TAB,ResourceLocation.withDefaultNamespace("natural_blocks"));
        ItemGroupEvents.modifyEntriesEvent(natural).register(e->{
            e.addAfter(Items.SNIFFER_EGG,WaxBlocks.SNIFFER_ITEM);
            e.addAfter(Items.TURTLE_EGG,WaxBlocks.TURTLE_ITEM);
        });
    }
}
