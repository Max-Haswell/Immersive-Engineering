import java.util.*;import blusunrize.immersiveengineering.api.energy.DieselHandler;import blusunrize.immersiveengineering.common.util.compat.ForestryHoneyRecipes;import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.*;import net.minecraftforge.oredict.OreDictionary;
public class ForestryHoneyRecipesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static ItemStack ore(String name){ItemStack stack=new ItemStack(new Object());OreDictionary.ores.put(name,new ArrayList<ItemStack>(Arrays.asList(stack)));return stack;}
 public static void main(String[]args){
  check(ForestryHoneyRecipes.register()==0);Fluid honey=new Fluid();FluidRegistry.fluids.put("for.honey",honey);
  ItemStack drop=ore("dropHoney"),dew=ore("dropHoneydew");check(ForestryHoneyRecipes.register()==2 && ForestryHoneyRecipes.register()==0);
  for(ItemStack in:new ItemStack[]{drop,dew}) {DieselHandler.SqueezerRecipe r=DieselHandler.findSqueezerRecipe(in);check(r!=null && r.output==null && r.fluid.fluid==honey && r.fluid.amount==100 && r.time==80);}
  DieselHandler.squeezerList.clear();DieselHandler.addSqueezerRecipe(drop,80,new FluidStack(honey,20),null);
  check(ForestryHoneyRecipes.register()==1 && DieselHandler.findSqueezerRecipe(drop).fluid.amount==20);
  DieselHandler.squeezerList.clear();OreDictionary.getOres("dropHoney").add(null);check(ForestryHoneyRecipes.register()==1 && DieselHandler.findSqueezerRecipe(drop)==null);
 }
}
