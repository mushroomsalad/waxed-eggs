package salad.waxedeggs;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;

public final class Init implements ModInitializer {
    @Override public void onInitialize() {
        var natural = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.parse("minecraft:natural_blocks"));
        CreativeModeTabEvents.modifyOutputEvent(natural).register(out->{
            out.insertAfter(Items.SNIFFER_EGG, WaxBlocks.SNIFFER_ITEM);
            out.insertAfter(Items.TURTLE_EGG, WaxBlocks.TURTLE_ITEM);
        });
    }
}
