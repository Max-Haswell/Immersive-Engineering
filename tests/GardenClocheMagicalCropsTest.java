import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheMagicalCrops;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public class GardenClocheMagicalCropsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static String key(String n){return "magicalcrops:magicalcrops_"+n;}
 public static void main(String[] args){
  check(GardenClocheMagicalCrops.register()==0);
  Object ironSeed=new Object(),ironEssence=new Object(),minicioSeed=new Object(),minicioEssence=new Object();
  Block ironBlock=new Block(),minicioBlock=new Block();
  GameRegistry.items.put(key("IronSeeds"),ironSeed);GameRegistry.blocks.put(key("IronCrop"),ironBlock);
  check(GardenClocheMagicalCrops.register()==0);
  GameRegistry.items.put(key("IronEssence"),ironEssence);
  GameRegistry.items.put(key("MinicioSeeds"),minicioSeed);GameRegistry.items.put(key("1MinicioEssence"),minicioEssence);GameRegistry.blocks.put(key("MinicioCrop"),minicioBlock);
  GameRegistry.items.put(key("GoldSeeds"),new Object());GameRegistry.items.put(key("GoldEssence"),new Object());GameRegistry.blocks.put(key("GoldCrop"),Blocks.air);
  check(GardenClocheMagicalCrops.register()==2 && GardenClocheMagicalCrops.register()==0);
  GardenClocheRecipe iron=GardenClocheRecipe.find(new ItemStack(ironSeed),new ItemStack(Blocks.dirt));
  GardenClocheRecipe minicio=GardenClocheRecipe.find(new ItemStack(minicioSeed),new ItemStack(Blocks.dirt));
  check(iron!=null && iron.getRenderBlock()==ironBlock && iron.getMaxStage()==7 && iron.getGrowthDivisor()==1);
  check(iron.getOutputs().length==1 && iron.getOutputs()[0].getItem()==ironEssence && iron.getOutputs()[0].stackSize==1);
  check(minicio!=null && minicio.getRenderBlock()==minicioBlock && minicio.getOutputs()[0].getItem()==minicioEssence);
  check(GardenClocheRecipe.find(new ItemStack(ironSeed),new ItemStack(Blocks.sand))==null);
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(ironEssence));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(minicioSeed));check(nei.arecipes.size()==1);
  // Exercise all supported type/name pairs, including the exceptional Minicio name.
  for(GardenClocheRecipe recipe:GardenClocheRecipe.getRecipes())GardenClocheRecipe.removeRecipe(recipe);
  String[] types={"Air","Coal","Dye","Earth","Fire","Nature","Minicio","Water","Redstone","Glowstone","Obsidian","Nether","Iron","Gold","Lapis","Experience","Quartz","Diamond","Emerald","Blaze","Creeper","Enderman","Ghast","Skeleton","Slime","Spider","Wither","Chicken","Cow","Pig","Sheep", "Aluminium","Ardite","Cobalt","Copper","CertusQuartz","Lead","Nickel","Osmium","Peridot","Ruby","Sapphire","Platinum","Rubber","Silver","Tin","Sulfur","Yellorite","Alumite","Blizz","Bronze","Electrum","Enderium","Fluix","Invar","Lumium","Manasteel","Manyullyn","Saltpeter","Signalum","Steel","Terrasteel"};
  for(String type:types){GameRegistry.items.put(key(type+"Seeds"),new Object());GameRegistry.items.put(key((type.equals("Minicio")?"1Minicio":type)+"Essence"),new Object());GameRegistry.blocks.put(key(type+"Crop"),new Block());}
  check(GardenClocheMagicalCrops.register()==62);
  check(GardenClocheMagicalCrops.register()==0 && GardenClocheRecipe.getRecipes().size()==62);
  for(String type:types){GardenClocheRecipe r=GardenClocheRecipe.find(new ItemStack(GameRegistry.items.get(key(type+"Seeds"))),new ItemStack(Blocks.dirt));
   check(r!=null && r.getOutputs()[0].getItem()==GameRegistry.items.get(key((type.equals("Minicio")?"1Minicio":type)+"Essence")) && r.getRenderBlock()==GameRegistry.blocks.get(key(type+"Crop")));}
 }
}
