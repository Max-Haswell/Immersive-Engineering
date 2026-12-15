import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheHarvestCraft;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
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
  check(GardenClocheHarvestCraft.registerFruitTrees()==0);
  GameRegistry.blocks.put("harvestcraft:pamalmondSapling",new Block());
  check(GardenClocheHarvestCraft.registerFruitTrees()==0); // missing product
  GameRegistry.blocks.clear();
  String[] trees={"almond","apple","apricot","avocado","banana","cashew","cherry","chestnut","cinnamon","coconut","date","dragonfruit","durian","fig","grapefruit","lemon","lime","mango","maple","nutmeg","olive","orange","papaya","paperbark","peach","pear","pecan","peppercorn","persimmon","pistachio","plum","pomegranate","starfruit","vanillabean","walnut"};
  for(String name:trees) {
   GameRegistry.blocks.put("harvestcraft:pam"+name+"Sapling",new Block());
   if(!name.equals("apple") && !name.equals("paperbark")) GameRegistry.items.put("harvestcraft:"+(name.equals("maple")?"maplesyrup":name)+"Item",new Object());
  }
  check(GardenClocheHarvestCraft.registerFruitTrees()==35);
  for(String name:trees) {
   Block sapling=GameRegistry.blocks.get("harvestcraft:pam"+name+"Sapling");
   GardenClocheRecipe tree=GardenClocheRecipe.find(new ItemStack(sapling),new ItemStack(Blocks.dirt));
   Object expected=name.equals("apple")?Items.apple:name.equals("paperbark")?Items.paper:GameRegistry.items.get("harvestcraft:"+(name.equals("maple")?"maplesyrup":name)+"Item");
   check(tree!=null && tree.getRenderBlock()==sapling && tree.getOutputs().length==1 && tree.getOutputs()[0].getItem()==expected && tree.getOutputs()[0].stackSize==2);
   check(GardenClocheRecipe.find(new ItemStack(sapling),new ItemStack(Items.water_bucket))==null);
  }
  NEIGardenClocheHandler treeNei=new NEIGardenClocheHandler();
  treeNei.loadCraftingRecipes(new ItemStack(Items.paper));check(treeNei.arecipes.size()==1);
  treeNei.arecipes.clear();treeNei.loadUsageRecipes(new ItemStack(GameRegistry.blocks.get("harvestcraft:pammapleSapling")));check(treeNei.arecipes.size()==1);

  Object berrySeed=new Object(),berryFood=new Object(),teaSeed=new Object(),teaFood=new Object();
  Object coffeeSeed=new Object(),coffeeFood=new Object(),mustardSeed=new Object(),mustardFood=new Object();
  Block berry=new Block(),tea=new Block(),coffee=new Block(),mustard=new Block();
  register("blackberry","blackberry",berrySeed,berryFood,berry);
  register("tea","tealeaf",teaSeed,teaFood,tea);
  register("coffee","coffeebean",coffeeSeed,coffeeFood,coffee);
  register("mustard","mustardseeds",mustardSeed,mustardFood,mustard);
  Object absentSeed=new Object();register("barley","barley",absentSeed,new Object(),null);
  Object riceSeed=new Object(),riceFood=new Object(),cranberrySeed=new Object(),seaweedSeed=new Object();
  register("rice","rice",riceSeed,riceFood,new Block());
  register("cranberry","cranberry",cranberrySeed,new Object(),new Block());
  register("seaweed","seaweed",seaweedSeed,new Object(),new Block());
  Object root=new Object(),spiceFood=new Object();
  register("spiceleaf","spiceleaf",null,spiceFood,new Block());GameRegistry.items.put("harvestcraft:ediblerootItem",root);
  Object foodOnly=new Object();register("asparagus","asparagus",null,foodOnly,new Block());
  Object cactusSeed=new Object(),mushroomSeed=new Object();
  register("cactusfruit","cactusfruit",cactusSeed,new Object(),new Block());
  register("whitemushroom","whitemushroom",mushroomSeed,new Object(),new Block());
  check(GardenClocheHarvestCraft.registerCrops()==12);
  check(GardenClocheHarvestCraft.registerCrops()==0 && GardenClocheHarvestCraft.registerFruitTrees()==0);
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
  check(GardenClocheRecipe.find(new ItemStack(absentSeed),soil)==null);
  check(GardenClocheRecipe.find(new ItemStack(foodOnly),soil)!=null);
  GardenClocheRecipe foodRecipe=GardenClocheRecipe.find(new ItemStack(berryFood),soil);
  check(foodRecipe!=null && foodRecipe.getOutputs().length==1 && foodRecipe.getOutputs()[0].stackSize==3);
  check(GardenClocheRecipe.find(new ItemStack(root),soil).getOutputs()[0].getItem()==spiceFood);
  for(Object item:new Object[]{riceSeed,riceFood,cranberrySeed,seaweedSeed}) {
   check(GardenClocheRecipe.find(new ItemStack(item),new ItemStack(Items.water_bucket))!=null);
   check(GardenClocheRecipe.find(new ItemStack(item),soil)==null);
  }
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(berryFood));
  check(nei.arecipes.size()==2 && nei.arecipes.get(0).getResult().item.getItem()==berryFood);
  nei.arecipes.clear();nei.loadUsageRecipes(seed);check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(riceFood));check(nei.arecipes.size()==1 && nei.arecipes.get(0).getIngredients().get(1).item.getItem()==Items.water_bucket);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(Items.water_bucket));check(nei.arecipes.size()==6);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(cactusSeed));check(nei.arecipes.size()==1 && nei.arecipes.get(0).getIngredients().get(1).item.getItem()==Blocks.sand);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(mushroomSeed));check(nei.arecipes.size()==1 && nei.arecipes.get(0).getIngredients().get(1).item.getItem()==Blocks.log);
 }
}
