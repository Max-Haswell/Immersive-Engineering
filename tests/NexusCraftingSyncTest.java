import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import net.minecraft.item.*;import net.minecraft.item.crafting.*;import net.minecraftforge.oredict.*;import java.util.*;
public class NexusCraftingSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static class Custom extends ShapelessOreRecipe {Custom(ItemStack o){super(o);}}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),cu=new Item(),pb=new Item(),n=new Item(),block=new Item();NexusStackMapping m=new NexusStackMapping(oldOre,oldIngot,cu,pb,n);
  ShapedOreRecipe pack=new ShapedOreRecipe(new ItemStack(block,1,0),new ItemStack(oldIngot,1,0));
  ShapelessOreRecipe unpack=new ShapelessOreRecipe(new ItemStack(oldIngot,9,2),new ItemStack(block,1,2));
  ShapelessOreRecipe tagged=new ShapelessOreRecipe(new ItemStack(oldIngot,1,0));tagged.getRecipeOutput().tagged=true;
  Custom custom=new Custom(new ItemStack(oldIngot,1,0));
  blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList ie=new blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList(new ItemStack(oldIngot,2,0),new ItemStack(oldOre,1,0));
  List<Object> recipes=CraftingManager.getInstance().list;recipes.add(pack);recipes.add(unpack);recipes.add(tagged);recipes.add(custom);recipes.add(ie);
  check(NexusCraftingSync.synchronize(null)==0 && NexusCraftingSync.synchronize(m)==3);
  check(pack.getInput()[0] instanceof ArrayList && ((ItemStack)((ArrayList<?>)pack.getInput()[0]).get(0)).item==oldIngot && ((ItemStack)((ArrayList<?>)pack.getInput()[0]).get(1)).item==n);
  check(unpack.getRecipeOutput().item==n && unpack.getRecipeOutput().meta==2 && unpack.getRecipeOutput().stackSize==9);
  check(tagged.getRecipeOutput().item==oldIngot && custom.getRecipeOutput().item==oldIngot && recipes.get(0)==pack && recipes.get(1)==unpack);
  check(ie.getRecipeOutput().item==n && ie.getRecipeOutput().stackSize==2 && ie.getInput()[0] instanceof ArrayList && ((ItemStack)((ArrayList<?>)ie.getInput()[0]).get(1)).item==cu);
  check(NexusCraftingSync.synchronize(m)==0);
 }
}
