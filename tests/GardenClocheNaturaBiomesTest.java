import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheNatura;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheBiomesOPlenty;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class GardenClocheNaturaBiomesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void item(String mod,String name,Object item){GameRegistry.items.put(mod+":"+name,item);}
 static void block(String mod,String name,Block b){GameRegistry.blocks.put(mod+":"+name,b);}
 public static void main(String[] args){
  check(GardenClocheNatura.register()==0 && !GardenClocheBiomesOPlenty.register());
  Object seed=new Object(),produce=new Object(),bushItem=new Object(),netherBushItem=new Object(),berry=new Object(),netherBerry=new Object();
  Block crops=new Block(),bush=new Block(),netherBush=new Block();
  item("Natura","barley.seed",seed);item("Natura","barleyFood",produce);block("Natura","N Crops",crops);
  item("Natura","BerryBush",bushItem);item("Natura","NetherBerryBush",netherBushItem);
  item("Natura","berry",berry);item("Natura","berry.nether",netherBerry);
  block("Natura","BerryBush",bush);block("Natura","NetherBerryBush",netherBush);
  check(GardenClocheNatura.register()==10 && GardenClocheNatura.register()==0);
  ItemStack dirt=new ItemStack(Blocks.dirt),nether=new ItemStack(Blocks.netherrack);
  GardenClocheRecipe barley=GardenClocheRecipe.find(new ItemStack(seed,1,0),dirt);
  GardenClocheRecipe cotton=GardenClocheRecipe.find(new ItemStack(seed,1,1),dirt);
  check(barley!=null && barley.getOutputs()[0].getItem()==produce && barley.getOutputs()[0].getItemDamage()==0);
  check(barley.getRenderStage(0)==0 && barley.getRenderStage(1)==3 && barley.getOutputs()[1].getItem()==seed);
  check(cotton!=null && cotton.getOutputs()[0].getItemDamage()==3 && cotton.getRenderBlock()==crops);
  check(cotton.getRenderStage(0)==4 && cotton.getRenderStage(.5f)==6 && cotton.getRenderStage(1)==8);
  check(GardenClocheRecipe.find(new ItemStack(seed,1,2),dirt)==null);
  for(int i=0;i<4;i++){
   GardenClocheRecipe a=GardenClocheRecipe.find(new ItemStack(bushItem,1,i),dirt);
   GardenClocheRecipe b=GardenClocheRecipe.find(new ItemStack(netherBushItem,1,i),nether);
   check(a!=null && b!=null && a.getRenderBlock()==bush && b.getRenderBlock()==netherBush);
   check(a.getOutputs()[0].getItem()==berry && a.getOutputs()[0].getItemDamage()==i && a.getResetPercent()==66);
   check(b.getOutputs()[0].getItem()==netherBerry && b.getOutputs()[0].getItemDamage()==i);
   check(a.getRenderStage(0)==i && a.getRenderStage(1)==i+12 && a.getRenderStage(.5f)==i+8);
   check(a.getRenderStage(Float.NaN)==i && a.getRenderStage(Float.POSITIVE_INFINITY)==i+12);
   check(GardenClocheRecipe.find(new ItemStack(netherBushItem,1,i),dirt)==null);
  }
  // Independently missing block or item must not register incomplete mushroom recipes.
  check(GardenClocheBiomesOPlenty.registerMushrooms()==0);
  Object naturashroom=new Object(),bopShroom=new Object();Block naturaPlant=new Block(),bopPlant=new Block();
  item("BiomesOPlenty","mushrooms",bopShroom);check(GardenClocheBiomesOPlenty.registerMushrooms()==0);
  GameRegistry.items.remove("BiomesOPlenty:mushrooms");block("BiomesOPlenty","mushrooms",bopPlant);check(GardenClocheBiomesOPlenty.registerMushrooms()==0);
  GameRegistry.blocks.remove("BiomesOPlenty:mushrooms");
  item("Natura","Glowshroom",naturashroom);block("Natura","Glowshroom",naturaPlant);
  item("BiomesOPlenty","mushrooms",bopShroom);block("BiomesOPlenty","mushrooms",bopPlant);
  // Natura registration is tested on a fresh subset by removing the other entries from the fake registry.
  GameRegistry.blocks.remove("Natura:N Crops");GameRegistry.blocks.remove("Natura:BerryBush");GameRegistry.blocks.remove("Natura:NetherBerryBush");
  check(GardenClocheNatura.register()==6 && GardenClocheBiomesOPlenty.registerMushrooms()==34);
  check(GardenClocheNatura.register()==0 && GardenClocheBiomesOPlenty.registerMushrooms()==0);
  ItemStack[] bopSoils={new ItemStack(Blocks.mycelium),new ItemStack(Blocks.dirt),new ItemStack(Blocks.dirt,1,1),new ItemStack(Blocks.dirt,1,2),new ItemStack(Blocks.grass)};
  for(int meta=0;meta<3;meta++) for(ItemStack soil:new ItemStack[]{new ItemStack(Blocks.mycelium),new ItemStack(Blocks.dirt,1,2)}){
   GardenClocheRecipe r=GardenClocheRecipe.find(new ItemStack(naturashroom,1,meta),soil);
   check(r!=null && r.getOutputs()[0].getItem()==naturashroom && r.getOutputs()[0].getItemDamage()==meta && r.getOutputs()[0].stackSize==2);
   check(r.getRenderBlock()==naturaPlant && r.getRenderStage(0)==meta && r.getRenderStage(.5f)==meta && r.getRenderStage(1)==meta);
  }
  check(GardenClocheRecipe.find(new ItemStack(naturashroom,1,3),new ItemStack(Blocks.mycelium))==null);
  check(GardenClocheRecipe.find(new ItemStack(naturashroom,1,1),dirt)==null);
  for(int meta=0;meta<6;meta++)for(ItemStack soil:bopSoils){
   GardenClocheRecipe r=GardenClocheRecipe.find(new ItemStack(bopShroom,1,meta),soil);
   check(r!=null && r.getOutputs()[0].getItem()==bopShroom && r.getOutputs()[0].getItemDamage()==meta && r.getOutputs()[0].stackSize==2);
   check(r.getRenderBlock()==bopPlant && r.getRenderStage(0)==meta && r.getRenderStage(1)==meta);
  }
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,6),dirt)==null);
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,0),nether)!=null && GardenClocheRecipe.find(new ItemStack(bopShroom,1,3),nether)!=null);
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,1),nether)==null);
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,3),new ItemStack(Blocks.stone))!=null);
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,5),new ItemStack(Blocks.end_stone))!=null);
  check(GardenClocheRecipe.find(new ItemStack(bopShroom,1,4),new ItemStack(Blocks.end_stone))==null);
  net.minecraft.item.Item limited=new net.minecraft.item.Item(){public int getItemStackLimit(ItemStack value){return value.getItemDamage()==3 ? 1 : 64;}};
  item("BiomesOPlenty","mushrooms",limited);
  check(GardenClocheBiomesOPlenty.registerMushrooms()==27);
  check(GardenClocheRecipe.find(new ItemStack(limited,1,3),dirt)==null && GardenClocheRecipe.find(new ItemStack(limited,1,4),dirt)!=null);

  NEIGardenClocheHandler mushroomNei=new NEIGardenClocheHandler();mushroomNei.loadCraftingRecipes(new ItemStack(bopShroom,1,5));check(mushroomNei.arecipes.size()==6);
  mushroomNei.arecipes.clear();mushroomNei.loadUsageRecipes(new ItemStack(naturashroom,1,2));check(mushroomNei.arecipes.size()==2);
  GardenClocheRecipe copy=GardenClocheRecipe.withFertilizerEffect(GardenClocheRecipe.withGrowthDivisor(cotton,5),false);
  check(copy.getRenderStage(.5f)==6 && copy.getGrowthDivisor()==5 && !copy.isFertilizerEffective());
  boolean rejected=false;try{GardenClocheRecipe.withRenderStages(cotton,4,9,2);}catch(IllegalArgumentException ok){rejected=true;}check(rejected);
  check(GardenClocheBiomesOPlenty.registerExtras()==0);
  Object bambooItem=new Object(),saplingItem=new Object(),fruitItem=new Object(); Block bamboo=new Block(),saplings=new Block();
  item("BiomesOPlenty","bamboo",bambooItem); block("BiomesOPlenty","bamboo",bamboo);
  item("BiomesOPlenty","saplings",saplingItem); block("BiomesOPlenty","saplings",saplings);
  item("BiomesOPlenty","food",fruitItem);
  check(GardenClocheBiomesOPlenty.registerExtras()==3 && GardenClocheBiomesOPlenty.registerExtras()==0);
  GardenClocheRecipe br=GardenClocheRecipe.find(new ItemStack(bambooItem),dirt);
  check(br!=null && br.getOutputs()[0].getItem()==bambooItem && br.getOutputs()[0].stackSize==2 && br.getResetPercent()==66);
  GardenClocheRecipe ar=GardenClocheRecipe.find(new ItemStack(saplingItem,1,0),dirt);
  GardenClocheRecipe pr=GardenClocheRecipe.find(new ItemStack(saplingItem,1,15),dirt);
  check(ar!=null && ar.getOutputs()[0].getItem()==Items.apple && ar.getRenderBlock()==saplings);
  check(pr!=null && pr.getOutputs()[0].getItem()==fruitItem && pr.getOutputs()[0].getItemDamage()==8 && pr.getRenderStage(0)==15 && pr.getRenderStage(.5f)==15 && pr.getRenderStage(1)==15);
  check(GardenClocheRecipe.find(new ItemStack(saplingItem,1,1),dirt)==null);
  check(GardenClocheRecipe.find(new ItemStack(bambooItem),nether)==null);
  Object bopSeed=new Object(),bopFood=new Object();Block turnip=new Block();
  item("BiomesOPlenty","turnipSeeds",bopSeed);item("BiomesOPlenty","food",bopFood);block("BiomesOPlenty","turnip",turnip);
  check(GardenClocheBiomesOPlenty.register() && !GardenClocheBiomesOPlenty.register());
  GardenClocheRecipe t=GardenClocheRecipe.find(new ItemStack(bopSeed),dirt);
  check(t!=null && t.getRenderBlock()==turnip && t.getOutputs()[0].getItem()==bopFood && t.getOutputs()[0].getItemDamage()==11 && t.getOutputs()[0].stackSize==2);
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(netherBerry,1,3));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(bopSeed));check(nei.arecipes.size()==1);
 }
}
