package test;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.WorldClocks;
import salad.waxedeggs.WaxBlocks;
import salad.waxedeggs.WaxData;
import salad.waxedeggs.WaxedEggs;

public final class Check {
    private static void ok(boolean result,String msg) { if(!result)throw new AssertionError(msg);System.out.println("PASS: "+msg); }
    private static InteractionResult use(ServerPlayer p, ItemStack st, BlockPos pos) {
        p.setItemInHand(InteractionHand.MAIN_HAND,st);
        return st.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false)));
    }
    private static void checkRecipe(ServerLevel l, String name, net.minecraft.world.item.Item vanilla, net.minecraft.world.item.Item waxed) {
        var id=net.minecraft.resources.Identifier.fromNamespaceAndPath("salad_waxed_eggs","waxed_"+name+"_from_honeycomb");
        var key=net.minecraft.resources.ResourceKey.create(Registries.RECIPE,id);
        var rm=l.getServer().getRecipeManager();
        var input=net.minecraft.world.item.crafting.CraftingInput.of(2,2,java.util.List.of(new ItemStack(vanilla),ItemStack.EMPTY,ItemStack.EMPTY,new ItemStack(Items.HONEYCOMB)));
        var holder=rm.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,input,l).orElseThrow();
        ok(holder.id().equals(key),"inventory 2x2 recipe resolves: "+name);
        var output=holder.value().assemble(input);
        ok(output.is(waxed)&&output.getCount()==1,"craft returns exactly one matching waxed egg: "+name);
        var bigger=net.minecraft.world.item.crafting.CraftingInput.of(3,3,java.util.List.of(ItemStack.EMPTY,new ItemStack(Items.HONEYCOMB),ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY,new ItemStack(vanilla)));
        ok(rm.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,bigger,l).orElseThrow().id().equals(key),"crafting table 3x3 shapeless placement reversed: "+name);
        var noHoney=net.minecraft.world.item.crafting.CraftingInput.of(1,1,java.util.List.of(new ItemStack(vanilla)));
        ok(!holder.value().matches(noHoney,l),"cannot craft without honeycomb: "+name);
        var alreadyWaxed=net.minecraft.world.item.crafting.CraftingInput.of(2,1,java.util.List.of(new ItemStack(waxed),new ItemStack(Items.HONEYCOMB)));
        ok(!holder.value().matches(alreadyWaxed,l),"cannot craft from an already-waxed egg: "+name);
        var adv=net.minecraft.resources.Identifier.fromNamespaceAndPath("salad_waxed_eggs","recipes/building_blocks/waxed_"+name+"_from_honeycomb");
        ok(l.getServer().getAdvancements().get(adv)!=null,"recipe unlock advancement loaded: "+name);
    }
    public static void run(ServerLevel l) throws Exception {
        var player = new ServerPlayer(l.getServer(),l,new GameProfile(UUID.randomUUID(),"wax-test"),ClientInformation.createDefault()){
            @Override public void awardStat(Stat<?> st,int v){}
            @Override public GameType gameMode(){return GameType.SURVIVAL;}
        };
        GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
        BlockPos s=l.getLevelData().getRespawnData().pos().offset(32,0,32).atY(100),t=s.east(2);
        l.setBlockAndUpdate(s.below(),Blocks.MOSS_BLOCK.defaultBlockState());
        l.setBlockAndUpdate(t.below(),Blocks.SAND.defaultBlockState());
        BlockState s1=Blocks.SNIFFER_EGG.defaultBlockState().setValue(SnifferEggBlock.HATCH,1);
        BlockState t1=Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.HATCH,1).setValue(TurtleEggBlock.EGGS,3);
        l.setBlockAndUpdate(s,s1); l.setBlockAndUpdate(t,t1);
        player.snapTo(s.getX(),s.getY()+1,s.getZ()+1,0,0);
        var honey=new ItemStack(Items.HONEYCOMB,4);
        ok(use(player,honey,s).consumesAction()&&honey.getCount()==3,"sniffer wax consumes one");
        ok(use(player,honey,t).consumesAction()&&honey.getCount()==2,"turtle wax consumes one");
        BlockState ws=l.getBlockState(s),wt=l.getBlockState(t);
        ok(ws.is(WaxBlocks.SNIFFER)&& wt.is(WaxBlocks.TURTLE),"native waxed block registry IDs");
        ok(ws.getValue(SnifferEggBlock.HATCH)==1 && wt.getValue(TurtleEggBlock.HATCH)==1 && wt.getValue(TurtleEggBlock.EGGS)==3,"both hatch stages and turtle cluster count preserved");
        ok(!use(player,honey,t).consumesAction()&&honey.getCount()==2,"duplicate wax costs nothing");
        ok(WaxBlocks.SNIFFER.asItem()==WaxBlocks.SNIFFER_ITEM && WaxBlocks.TURTLE.asItem()==WaxBlocks.TURTLE_ITEM,"distinct block-item mapping for Jade and pick block");
        ok(Block.stateById(Block.getId(ws))==ws && Block.stateById(Block.getId(wt))==wt,"custom block state runtime IDs round-trip");
        ok(BlockState.CODEC.parse(JsonOps.INSTANCE,BlockState.CODEC.encodeStart(JsonOps.INSTANCE,wt).getOrThrow()).getOrThrow()==wt,"waxed turtle state codec round-trips persisted identity and properties");
        ok(BlockState.CODEC.parse(JsonOps.INSTANCE,BlockState.CODEC.encodeStart(JsonOps.INSTANCE,ws).getOrThrow()).getOrThrow()==ws,"waxed sniffer state codec round-trips persisted identity and properties");
        ws.tick(l,s,l.getRandom()); ok(l.getBlockState(s)==ws,"waxed sniffer scheduled tick frozen");
        var clock=l.registryAccess().getOrThrow(WorldClocks.OVERWORLD);
        for(int time:new int[]{21600,22000,23000,0,1000,12000}){
            l.clockManager().setTotalTicks(clock,time); l.environmentAttributes().invalidateTickCache();
            if(l.environmentAttributes().getValue(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE,t)>=.95f)break;
        }
        ok(l.environmentAttributes().getValue(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE,t)>=.95f,"vanilla hatch window active");
        for(int i=0;i<16;i++)wt.randomTick(l,t,l.getRandom());
        ok(l.getBlockState(t)==wt,"waxed turtle hatch and count frozen");
        var stomp=TurtleEggBlock.class.getDeclaredMethod("destroyEgg",net.minecraft.world.level.Level.class,BlockState.class,BlockPos.class,net.minecraft.world.entity.Entity.class,int.class);
        stomp.setAccessible(true);stomp.invoke(WaxBlocks.TURTLE,l,wt,t,player,1);
        ok(l.getBlockState(t)==wt,"ordinary deterministic trampling blocked");
        var zombie=(PathfinderMob)EntityTypes.ZOMBIE.create(l,EntitySpawnReason.COMMAND);
        var goal=new RemoveBlockGoal(Blocks.TURTLE_EGG,zombie,1.0,10);
        var target=RemoveBlockGoal.class.getDeclaredMethod("isValidTarget",net.minecraft.world.level.LevelReader.class,BlockPos.class);target.setAccessible(true);
        l.setBlockAndUpdate(t.above(),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(t.above(2),Blocks.AIR.defaultBlockState());
        ok(!(boolean)target.invoke(goal,l,t),"zombie destructive goal rejects native waxed turtle egg");
        var drops=Block.getDrops(ws,l,s,null,player,ItemStack.EMPTY);
        ok(drops.size()==1 && drops.getFirst().is(WaxBlocks.SNIFFER_ITEM),"sniffer loot returns waxed item");
        var silk=new ItemStack(Items.DIAMOND_PICKAXE);
        silk.enchant(l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
        drops=Block.getDrops(wt,l,t,null,player,silk);
        ok(drops.size()==1 && drops.getFirst().is(WaxBlocks.TURTLE_ITEM),"turtle Silk Touch returns waxed item");
        ok(Block.getDrops(wt,l,t,null,player,new ItemStack(Items.DIAMOND_PICKAXE)).isEmpty(),"turtle without Silk Touch still has vanilla no-drop behavior");
        var axe=new ItemStack(Items.IRON_AXE);
        ok(use(player,axe,s).consumesAction()&&axe.getDamageValue()==1&&l.getBlockState(s)==s1,"scraping sniffer restores vanilla egg and stage");
        ok(use(player,axe,t).consumesAction()&&axe.getDamageValue()==2&&l.getBlockState(t)==t1,"scraping turtle restores vanilla cluster and stage");
        ok((boolean)target.invoke(goal,l,t),"zombie destructive goal still accepts ordinary egg");
        s1.tick(l,s,l.getRandom());ok(l.getBlockState(s).getValue(SnifferEggBlock.HATCH)==2,"sniffer incubation resumes");
        for(int i=0;i<16&&l.getBlockState(t)==t1;i++)t1.randomTick(l,t,l.getRandom());
        ok(l.getBlockState(t).getValue(TurtleEggBlock.HATCH)==2,"turtle incubation resumes");
        // Legacy beta.1 locations remain protected until scraped or upgraded by honeycomb.
        WaxData.of(l).wax(t);
        ok(!(boolean)target.invoke(goal,l,t),"legacy waxed turtle egg rejected by zombie goal");
        int before=honey.getCount();ok(use(player,honey,t).consumesAction()&&honey.getCount()==before&&l.getBlockState(t).is(WaxBlocks.TURTLE),"legacy wax converts with no duplicate wax cost");
        l.setBlockAndUpdate(t,Blocks.AIR.defaultBlockState());
        l.setBlockAndUpdate(t,t1);ok(!WaxedEggs.isWaxed(l,t),"replacement normal egg is not waxed");
        net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(l.enabledFeatures(),false,l.registryAccess());
        var natural=BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.minecraft.resources.Identifier.parse("minecraft:natural_blocks"));
        ok(natural.contains(new ItemStack(WaxBlocks.SNIFFER_ITEM)) && natural.contains(new ItemStack(WaxBlocks.TURTLE_ITEM)), "both waxed items appear in natural creative tab");
        ok(new ItemStack(WaxBlocks.SNIFFER_ITEM).getRarity()==net.minecraft.world.item.Rarity.UNCOMMON && new ItemStack(WaxBlocks.SNIFFER_ITEM).getRarity()==new ItemStack(Items.SNIFFER_EGG).getRarity(),"waxed sniffer uses vanilla uncommon (yellow) rarity");
        ok(new ItemStack(WaxBlocks.TURTLE_ITEM).getRarity()==new ItemStack(Items.TURTLE_EGG).getRarity(),"waxed turtle keeps vanilla rarity");
        checkRecipe(l,"sniffer_egg",Items.SNIFFER_EGG,WaxBlocks.SNIFFER_ITEM);
        checkRecipe(l,"turtle_egg",Items.TURTLE_EGG,WaxBlocks.TURTLE_ITEM);
        l.getDataStorage().saveAndJoin();
        System.out.println("All checks complete in disposable GameTest world.");
    }
}
