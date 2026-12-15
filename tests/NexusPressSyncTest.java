import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.api.ComparableItemStack;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import net.minecraft.item.*;import java.util.*;
public class NexusPressSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),cu=new Item(),pb=new Item(),n=new Item(),block=new Item(),mold=new Item();
  NexusStackMapping mapping=new NexusStackMapping(oldOre,oldIngot,cu,pb,n);ItemStack moldStack=new ItemStack(mold,1,6);
  ComparableItemStack key=new ComparableItemStack(moldStack);
  MetalPressRecipe pack=new MetalPressRecipe(new ItemStack(block,1,0),new ItemStack(oldIngot,9,0),moldStack,3200).setInputSize(9);pack.mold.useNBT=true;pack.mold.ignoreOreDict=true;pack.mold.oreID=17;
  MetalPressRecipe unpack=new MetalPressRecipe(new ItemStack(oldIngot,9,2),new ItemStack(block,1,2),moldStack,3200);
  MetalPressRecipe tagged=new MetalPressRecipe(new ItemStack(oldIngot,1,0),new ItemStack(block,1,0),moldStack,1);tagged.output.tagged=true;
  MetalPressRecipe.recipeList.put(key,pack);MetalPressRecipe.recipeList.put(key,unpack);MetalPressRecipe.recipeList.put(key,tagged);
  check(NexusPressSync.synchronize(null)==0 && NexusPressSync.synchronize(mapping)==2);
  List<MetalPressRecipe> recipes=MetalPressRecipe.recipeList.get(key);MetalPressRecipe p=recipes.get(0),u=recipes.get(1);
  check(p!=pack && p.input instanceof ArrayList && ((ArrayList<?>)p.input).size()==2 && ((ItemStack)((ArrayList<?>)p.input).get(0)).item==oldIngot && ((ItemStack)((ArrayList<?>)p.input).get(1)).item==n && p.energy==3200 && p.inputSize==9);
  check(p.mold.useNBT && p.mold.ignoreOreDict && p.mold.oreID==17 && p.mold.stack.meta==6);
  check(u.output.item==n && u.output.meta==2 && u.output.stackSize==9 && u.input==unpack.input && u.energy==3200);
  check(recipes.get(2)==tagged && NexusPressSync.synchronize(mapping)==0);
  ArrayList<ItemStack> local=new ArrayList<ItemStack>();local.add(new ItemStack(oldIngot,1,2));
  MetalPressRecipe listRecipe=new MetalPressRecipe(new ItemStack(block,1,0),local,moldStack,1234).setInputSize(4);MetalPressRecipe.recipeList.put(key,listRecipe);
  check(NexusPressSync.synchronize(mapping)==1);
  MetalPressRecipe updated=recipes.get(3);
  check(updated.input!=local && ((ArrayList<?>)updated.input).size()==2 && ((ItemStack)((ArrayList<?>)updated.input).get(1)).item==n && updated.inputSize==4 && updated.energy==1234 && local.size()==1);
  check(NexusPressSync.synchronize(mapping)==0);
 }
}
