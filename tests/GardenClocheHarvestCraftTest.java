import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheHarvestCraft;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public class GardenClocheHarvestCraftTest {
 static void check(boolean b){if(!b) throw new AssertionError();}
 static void register(String seed,String crop,Object seedItem,Object food,Block plant){
  if(seedItem!=null)GameRegistry.items.put("harvestcraft:"+seed+"seedItem",seedItem);
  if(food!=null)GameRegistry.items.put("harvestcraft:"+crop+"Item",food);
  if(plant!=null)GameRegistry.blocks.put("harvestcraft:pam"+crop+"Crop",plant);
 }
 public static void main(String[] args){
  check(GardenClocheHarvestCraft.registerCrops()==0);
  Object berrySeed=new Object(),berryFood=new Object(),teaSeed=new Object(),teaFood=new Object();
  Object coffeeSeed=new Object(),coffeeFood=new Object(),mustardSeed=new Object(),mustardFood=new Object();
  Block berry=new Block(),tea=new Block(),coffee=new Block(),mustard=new Block();
  register("blackberry","blackberry",berrySeed,berryFood,berry);
  register("tea","tealeaf",teaSeed,teaFood,tea);
  register("coffee","coffeebean",coffeeSeed,coffeeFood,coffee);
  register("mustard","mustardseeds",mustardSeed,mustardFood,mustard);
  Object absentSeed=new Object();register("barley","barley",absentSeed,new Object(),null);
  Object excluded=new Object();register("rice","rice",excluded,new Object(),new Block());
  Object cactusSeed=new Object(),mushroomSeed=new Object();
  register("cactusfruit","cactusfruit",cactusSeed,new Object(),new Block());
  register("whitemushroom","whitemushroom",mushroomSeed,new Object(),new Block());
  check(GardenClocheHarvestCraft.registerCrops()==6);
  check(GardenClocheRecipe.find(new ItemStack(cactusSeed),new ItemStack(Blocks.sand,1,1,null))!=null);
  check(GardenClocheRecipe.find(new ItemStack(cactusSeed),new ItemStack(Blocks.dirt))==null);
  check(GardenClocheRecipe.find(new ItemStack(mushroomSeed),new ItemStack(Blocks.log,1,3,null))!=null);
  check(GardenClocheRecipe.find(new ItemStack(mushroomSeed),new ItemStack(Blocks.dirt))==null);
  ItemStack soil=new ItemStack(Blocks.dirt),seed=new ItemStack(berrySeed);
  GardenClocheRecipe recipe=GardenClocheRecipe.find(seed,soil);
  check(recipe!=null && recipe.getRenderBlock()==berry && recipe.getMaxStage()==7);
  check(recipe.getOutputs().length==2 && recipe.getOutputs()[0].getItem()==berryFood && recipe.getOutputs()[0].stackSize==3 && recipe.getOutputs()[1].getItem()==berrySeed);
  check(GardenClocheRecipe.find(new ItemStack(teaSeed),soil).getOutputs()[0].getItem()==teaFood);
  check(GardenClocheRecipe.find(new ItemStack(coffeeSeed),soil).getRenderBlock()==coffee);
  check(GardenClocheRecipe.find(new ItemStack(mustardSeed),soil).getRenderBlock()==mustard);
  check(GardenClocheRecipe.find(new ItemStack(absentSeed),soil)==null && GardenClocheRecipe.find(new ItemStack(excluded),soil)==null);
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(berryFood));
  check(nei.arecipes.size()==1 && nei.arecipes.get(0).getResult().item.getItem()==berryFood);
  nei.arecipes.clear();nei.loadUsageRecipes(seed);check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(cactusSeed));check(nei.arecipes.size()==1 && nei.arecipes.get(0).getIngredients().get(1).item.getItem()==Blocks.sand);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(mushroomSeed));check(nei.arecipes.size()==1 && nei.arecipes.get(0).getIngredients().get(1).item.getItem()==Blocks.log);
 }
}
