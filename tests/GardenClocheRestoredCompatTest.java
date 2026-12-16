import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheGrowthcraft;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheEtFuturum;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheTConstruct;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class GardenClocheRestoredCompatTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void item(String mod,String name,Object value){GameRegistry.items.put(mod+":"+name,value);}
 static void block(String mod,String name,Block value){GameRegistry.blocks.put(mod+":"+name,value);}
 public static void main(String[] args){
  check(!GardenClocheGrowthcraft.rice() && !GardenClocheGrowthcraft.hops() && !GardenClocheGrowthcraft.grapes());
  check(!GardenClocheEtFuturum.register() && GardenClocheTConstruct.register()==0);
  Object rice=new Object();Block ricePlant=new Block();item("Growthcraft|Rice","grc.rice",rice);block("Growthcraft|Rice","grc.riceBlock",ricePlant);
  check(GardenClocheGrowthcraft.rice() && !GardenClocheGrowthcraft.hops());
  GardenClocheRecipe r=GardenClocheRecipe.find(new ItemStack(rice),new ItemStack(Items.water_bucket));
  check(r!=null && r.getRenderBlock()==ricePlant && r.getMaxStage()==7 && r.getOutputs()[0].getItem()==rice && r.getOutputs()[0].stackSize==2);
  check(GardenClocheRecipe.find(new ItemStack(rice),new ItemStack(Blocks.dirt))==null);
  Object hops=new Object(),hopsSeed=new Object(),grapes=new Object(),grapeSeed=new Object();Block hopVine=new Block(),grapeVine=new Block();
  item("Growthcraft|Hops","grc.hops",hops);item("Growthcraft|Hops","grc.hopSeeds",hopsSeed);block("Growthcraft|Hops","grc.hopVine",hopVine);
  item("Growthcraft|Grapes","grc.grapes",grapes);item("Growthcraft|Grapes","grc.grapeSeeds",grapeSeed);block("Growthcraft|Grapes","grc.grapeVine0",grapeVine);
  check(GardenClocheGrowthcraft.hops() && GardenClocheGrowthcraft.grapes());
  r=GardenClocheRecipe.find(new ItemStack(hopsSeed),new ItemStack(Blocks.dirt));check(r!=null && r.getOutputs()[0].getItem()==hops && r.getResetPercent()==66 && r.getMaxStage()==3);
  r=GardenClocheRecipe.find(new ItemStack(grapeSeed),new ItemStack(Blocks.dirt));check(r!=null && r.getOutputs()[0].getItem()==grapes && r.getRenderBlock()==grapeVine && r.getResetPercent()==66);
  check(!GardenClocheGrowthcraft.bamboo() && GardenClocheGrowthcraft.apples()==0);
  Object shoot=new Object(),bamboo=new Object(),appleSeed=new Object(),saplingItem=new Object();Block stalk=new Block(),sapling=new Block();
  item("Growthcraft|Bamboo","grc.bambooShootFood",shoot);item("Growthcraft|Bamboo","grc.bamboo",bamboo);block("Growthcraft|Bamboo","grc.bambooStalk",stalk);
  item("Growthcraft|Apples","grc.appleSeeds",appleSeed);item("Growthcraft|Apples","grc.appleSapling",saplingItem);block("Growthcraft|Apples","grc.appleSapling",sapling);
  check(GardenClocheGrowthcraft.bamboo() && GardenClocheGrowthcraft.apples()==2);
  check(!GardenClocheGrowthcraft.rice() && !GardenClocheGrowthcraft.hops() && !GardenClocheGrowthcraft.grapes() && !GardenClocheGrowthcraft.bamboo() && GardenClocheGrowthcraft.apples()==0);
  r=GardenClocheRecipe.find(new ItemStack(shoot),new ItemStack(Blocks.dirt));check(r!=null && r.getRenderBlock()==stalk && r.getOutputs()[0].getItem()==bamboo && r.getResetPercent()==66);
  for(Object item:new Object[]{appleSeed,saplingItem}) {r=GardenClocheRecipe.find(new ItemStack(item),new ItemStack(Blocks.dirt));check(r!=null && r.getOutputs()[0].getItem()==Items.apple && r.getOutputs()[0].stackSize==2);}
  check(!GardenClocheEtFuturum.registerBeetroot());
  Object beetSeed=new Object(),beetFood=new Object();Block beetCrop=new Block();
  item("etfuturum","beetroot_seeds",beetSeed);item("etfuturum","beetroot",beetFood);
  check(!GardenClocheEtFuturum.registerBeetroot());
  block("etfuturum","beetroots",beetCrop);
  GardenClocheRecipe beetPrior=GardenClocheRecipe.createRecipe(new ItemStack(beetSeed),new ItemStack(Blocks.dirt),new ItemStack[]{new ItemStack(Items.apple)},beetCrop,7);
  check(GardenClocheRecipe.registerRecipe(beetPrior) && !GardenClocheEtFuturum.registerBeetroot());
  check(GardenClocheRecipe.find(new ItemStack(beetSeed),new ItemStack(Blocks.dirt))==beetPrior);
  check(GardenClocheRecipe.removeRecipe(beetPrior) && GardenClocheEtFuturum.registerBeetroot() && !GardenClocheEtFuturum.registerBeetroot());
  r=GardenClocheRecipe.find(new ItemStack(beetSeed),new ItemStack(Blocks.dirt));
  check(r!=null && r.getRenderBlock()==beetCrop && r.getOutputs()[0].getItem()==beetFood && r.getOutputs()[0].stackSize==2 && r.getOutputs()[1].getItem()==beetSeed);
  Object berry=new Object();Block sweet=new Block();item("etfuturum","sweet_berries",berry);block("etfuturum","sweet_berry_bush",sweet);
  check(GardenClocheEtFuturum.register());r=GardenClocheRecipe.find(new ItemStack(berry),new ItemStack(Blocks.dirt));
  check(r!=null && r.getRenderBlock()==sweet && r.getMaxStage()==3 && r.getResetPercent()==33 && r.getRenderStyle()==GardenClocheRecipe.RenderStyle.BUSH && r.getOutputs()[0].stackSize==2);
  check(GardenClocheEtFuturum.registerExtras()==0);
  Object glow=new Object(),weeping=new Object(),twisting=new Object(),efBamboo=new Object();
  Block cave=new Block(),weep=new Block(),twist=new Block(),efStalk=new Block();
  item("etfuturum","glow_berries_item",glow);block("etfuturum","cave_vine",cave);
  item("etfuturum","weeping_vines",weeping);block("etfuturum","weeping_vines",weep);
  item("etfuturum","twisting_vines",twisting);block("etfuturum","twisting_vines",twist);
  item("etfuturum","bamboo",efBamboo);block("etfuturum","bamboo",efStalk);
  check(GardenClocheEtFuturum.registerExtras()==4);
  check(!GardenClocheEtFuturum.register() && GardenClocheEtFuturum.registerExtras()==0);
  r=GardenClocheRecipe.find(new ItemStack(glow),new ItemStack(Blocks.stone));
  check(r!=null && r.getRenderBlock()==cave && r.getRenderStage(0)==0 && r.getRenderStage(1)==1 && r.getRenderStyle()==GardenClocheRecipe.RenderStyle.HANGING && r.getOutputs()[0].stackSize==1);
  for(Object vine:new Object[]{weeping,twisting}) {r=GardenClocheRecipe.find(new ItemStack(vine),new ItemStack(Blocks.netherrack));check(r!=null && r.getResetPercent()==66 && r.getOutputs()[0].getItem()==vine);}
  r=GardenClocheRecipe.find(new ItemStack(efBamboo),new ItemStack(Blocks.dirt));check(r!=null && r.getRenderBlock()==efStalk && r.getRenderStyle()==GardenClocheRecipe.RenderStyle.THIN_STACK && r.getOutputs()[0].stackSize==2);
  Object fungus=new Object(),nylium=new Object();Block fungusBlock=new Block();
  item("etfuturum","nether_fungus",fungus);block("etfuturum","nether_fungus",fungusBlock);
  GameRegistry.blocks.remove("etfuturum:twisting_vines");
  check(GardenClocheEtFuturum.registerFungi()==4 && GardenClocheEtFuturum.registerFungi()==0);
  check(GardenClocheRecipe.find(new ItemStack(fungus,1,1),new ItemStack(Blocks.netherrack))==null);
  block("etfuturum","twisting_vines",twist);
  check(GardenClocheEtFuturum.registerFungi()==4 && GardenClocheEtFuturum.registerFungi()==0);
  item("etfuturum","nylium",nylium);check(GardenClocheEtFuturum.registerFungi()==2 && GardenClocheEtFuturum.registerFungi()==0);
  for(int type=0;type<2;type++) {
   ItemStack seed=new ItemStack(fungus,1,type),soil=new ItemStack(nylium,1,type);
   r=GardenClocheRecipe.find(seed,soil);check(r!=null && r.getRenderBlock()==fungusBlock && r.getRenderStage(0)==type && r.getRenderStage(1)==type && r.getOutputs()[0].getItemDamage()==type && r.getOutputs()[0].stackSize==2);
   check(GardenClocheRecipe.find(seed,new ItemStack(Blocks.netherrack))!=null && GardenClocheRecipe.find(seed,new ItemStack(Blocks.mycelium))!=null);
   check(GardenClocheRecipe.find(seed,new ItemStack(Blocks.dirt))!=null && GardenClocheRecipe.find(seed,new ItemStack(Blocks.grass))!=null);
   check(GardenClocheRecipe.find(seed,new ItemStack(Blocks.stone))==null);
  }
  Object first=new Object(),second=new Object(),oreberries=new Object();Block bush1=new Block(),bush2=new Block();
  item("TConstruct","ore.berries.one",first);item("TConstruct","ore.berries.two",second);item("TConstruct","oreBerries",oreberries);
  block("TConstruct","ore.berries.one",bush1);check(GardenClocheTConstruct.register()==4);
  check(GardenClocheTConstruct.register()==0);
  block("TConstruct","ore.berries.two",bush2);GameRegistry.items.remove("TConstruct:ore.berries.one");check(GardenClocheTConstruct.register()==2);
  check(GardenClocheTConstruct.register()==0);
  for(int i=0;i<6;i++){
   Object seed=i<4?first:second;int type=i%4;
   r=GardenClocheRecipe.find(new ItemStack(seed,1,type),new ItemStack(Blocks.dirt));
   check(r!=null && r.getOutputs()[0].getItem()==oreberries && r.getOutputs()[0].getItemDamage()==i && r.getOutputs()[0].stackSize==2);
   check(r.getRenderStage(0)==type && r.getRenderStage(1)==type+12 && r.getRenderStyle()==GardenClocheRecipe.RenderStyle.BUSH && r.getGrowthDivisor()==2 && !r.isFertilizerEffective() && r.getResetPercent()==66);
  }
  check(GardenClocheRecipe.find(new ItemStack(second,1,2),new ItemStack(Blocks.dirt))==null);
  Object otherSeed=new Object();item("TConstruct","ore.berries.one",otherSeed);
  net.minecraft.item.Item limited=new net.minecraft.item.Item(){public int getItemStackLimit(ItemStack value){return value.getItemDamage()==3?1:64;}};
  item("TConstruct","oreBerries",limited);
  check(GardenClocheTConstruct.register()==3);
  check(GardenClocheRecipe.find(new ItemStack(otherSeed,1,2),new ItemStack(Blocks.dirt))!=null && GardenClocheRecipe.find(new ItemStack(otherSeed,1,3),new ItemStack(Blocks.dirt))==null);

 }
}
