import java.util.*;
import blusunrize.immersiveengineering.common.util.compat.OptionalSqueezerRecipes;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.*;import net.minecraftforge.oredict.OreDictionary;
public class OptionalSqueezerRecipesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(!OptionalSqueezerRecipes.registerCanola() && !OptionalSqueezerRecipes.registerBeetroot());
  Object canola=new Object(),alternate=new Object(),beet=new Object();Fluid oil=new Fluid(),plant=new Fluid();
  FluidRegistry.fluids.put("canolaoil",oil);OreDictionary.ores.put("cropCanola",new ArrayList<ItemStack>());
  check(!OptionalSqueezerRecipes.registerCanola());
  OreDictionary.getOres("cropCanola").add(new ItemStack(canola));OreDictionary.getOres("cropCanola").add(new ItemStack(alternate));
  DieselHandler.addSqueezerRecipe(new ItemStack(alternate),80,new FluidStack(plant,1),null);
  check(OptionalSqueezerRecipes.registerCanola() && DieselHandler.squeezerList.size()==2);
  check(DieselHandler.findSqueezerRecipe(new ItemStack(alternate)).fluid.fluid==plant);
  check(DieselHandler.findSqueezerRecipe(new ItemStack(canola)).fluid.fluid==oil);
  check(!OptionalSqueezerRecipes.registerCanola() && DieselHandler.squeezerList.size()==2);
  ItemStack tagged=new ItemStack(new Object());tagged.tag=1;
  ItemStack wildcard=new ItemStack(new Object(),1,32767);
  OreDictionary.getOres("cropCanola").add(tagged);OreDictionary.getOres("cropCanola").add(wildcard);
  check(!OptionalSqueezerRecipes.registerCanola() && DieselHandler.squeezerList.size()==2);
  OreDictionary.getOres("cropCanola").remove(tagged);OreDictionary.getOres("cropCanola").remove(wildcard);
  DieselHandler.squeezerList.clear();check(OptionalSqueezerRecipes.registerCanola());
  DieselHandler.SqueezerRecipe r=DieselHandler.findSqueezerRecipe(new ItemStack(canola));
  check(r==DieselHandler.findSqueezerRecipe(new ItemStack(alternate)) && r.time==80 && r.fluid.fluid==oil && r.fluid.amount==80 && r.output==null);
  check(!OptionalSqueezerRecipes.registerCanola() && DieselHandler.squeezerList.size()==1);
  GameRegistry.sponge=new ItemStack(beet);check(!OptionalSqueezerRecipes.registerBeetroot());IEContent.fluidPlantoil=plant;
  check(OptionalSqueezerRecipes.registerBeetroot());r=DieselHandler.findSqueezerRecipe(new ItemStack(beet));
  check(r!=null && r.time==80 && r.fluid.fluid==plant && r.fluid.amount==60 && r.output==null);
  check(!OptionalSqueezerRecipes.registerBeetroot() && DieselHandler.squeezerList.size()==2);
 }
}
