import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import blusunrize.immersiveengineering.client.nei.NEIGardenClocheHandler;
import blusunrize.immersiveengineering.common.util.compat.GardenClocheActuallyAdditions;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
public class GardenClocheActuallyAdditionsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void item(String name,Object item){GameRegistry.items.put("ActuallyAdditions:"+name,item);}
 static void crop(String name,Object seed,Block block){item("item"+name+"Seed",seed);GameRegistry.blocks.put("ActuallyAdditions:block"+name,block);}
 public static void main(String[] args){
  check(GardenClocheActuallyAdditions.register()==0);
  crop("Rice",new Object(),new Block());
  check(GardenClocheActuallyAdditions.register()==0 && GardenClocheRecipe.getRecipes().isEmpty());
  Object coffeeSeed=new Object(),riceSeed=new Object(),canolaSeed=new Object(),flaxSeed=new Object();
  Object coffee=new Object(),food=new Object(),misc=new Object(),fertilizer=new Object();
  Block coffeeBlock=new Block(),riceBlock=new Block(),canolaBlock=new Block(),flaxBlock=new Block();
  crop("Coffee",coffeeSeed,coffeeBlock);crop("Rice",riceSeed,riceBlock);crop("Canola",canolaSeed,canolaBlock);crop("Flax",flaxSeed,flaxBlock);
  item("itemCoffeeBeans",coffee);item("itemFood",food);item("itemMisc",misc);item("itemFertilizer",fertilizer);
  check(GardenClocheActuallyAdditions.register()==4);
  int fertilisers=GardenClocheFertilizer.getEntries().size();
  check(GardenClocheActuallyAdditions.register()==0 && GardenClocheFertilizer.getEntries().size()==fertilisers);
  ItemStack dirt=new ItemStack(Blocks.dirt);
  GardenClocheRecipe c=GardenClocheRecipe.find(new ItemStack(coffeeSeed),dirt),r=GardenClocheRecipe.find(new ItemStack(riceSeed),dirt);
  GardenClocheRecipe n=GardenClocheRecipe.find(new ItemStack(canolaSeed),dirt),f=GardenClocheRecipe.find(new ItemStack(flaxSeed),dirt);
  check(c!=null && c.getRenderBlock()==coffeeBlock && c.getMaxStage()==7 && c.getOutputs()[0].getItem()==coffee && c.getOutputs()[0].stackSize==3);
  check(r!=null && r.getOutputs()[0].getItem()==food && r.getOutputs()[0].stackSize==2 && r.getOutputs()[0].getItemDamage()==16);
  check(n!=null && n.getOutputs()[0].getItem()==misc && n.getOutputs()[0].stackSize==3 && n.getOutputs()[0].getItemDamage()==13);
  check(f!=null && f.getOutputs()[0].getItem()==Items.string && f.getOutputs()[0].stackSize==4);
  check(c.getOutputs()[1].getItem()==coffeeSeed && GardenClocheRecipe.find(new ItemStack(coffeeSeed),new ItemStack(Blocks.sand))==null);
  check(GardenClocheFertilizer.findMultiplier(new ItemStack(fertilizer))==1.25f && GardenClocheFertilizer.findMultiplier(new ItemStack(fertilizer,1,1,null))==0f);
  NEIGardenClocheHandler nei=new NEIGardenClocheHandler();nei.loadCraftingRecipes(new ItemStack(misc,1,13,null));check(nei.arecipes.size()==1);
  nei.arecipes.clear();nei.loadUsageRecipes(new ItemStack(riceSeed));check(nei.arecipes.size()==1);
 }
}
