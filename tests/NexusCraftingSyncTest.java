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
  ArrayList<ItemStack> explicit=new ArrayList<ItemStack>();explicit.add(new ItemStack(oldOre,1,0));explicit.add(new ItemStack(oldIngot,1,2));
  net.minecraftforge.oredict.OreDictionary.registerOre("oreCopper",new ItemStack(oldOre,1,0));
  Object live=net.minecraftforge.oredict.OreDictionary.getOres("oreCopper");
  blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList ieLists=new blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList(new ItemStack(block,1,0),explicit,live);
  List<Object> recipes=CraftingManager.getInstance().list;recipes.add(pack);recipes.add(unpack);recipes.add(tagged);recipes.add(custom);recipes.add(ie);recipes.add(ieLists);
  check(NexusCraftingSync.synchronize(null)==0 && NexusCraftingSync.synchronize(m)==4);
  check(pack.getInput()[0] instanceof ArrayList && ((ItemStack)((ArrayList<?>)pack.getInput()[0]).get(0)).item==oldIngot && ((ItemStack)((ArrayList<?>)pack.getInput()[0]).get(1)).item==n);
  check(unpack.getRecipeOutput().item==n && unpack.getRecipeOutput().meta==2 && unpack.getRecipeOutput().stackSize==9);
  check(tagged.getRecipeOutput().item==oldIngot && custom.getRecipeOutput().item==oldIngot && recipes.get(0)==pack && recipes.get(1)==unpack);
  check(ie.getRecipeOutput().item==n && ie.getRecipeOutput().stackSize==2 && ie.getInput()[0] instanceof ArrayList && ((ItemStack)((ArrayList<?>)ie.getInput()[0]).get(1)).item==cu);
  ArrayList<?> updated=(ArrayList<?>)ieLists.getInput()[0];
  check(updated!=explicit && updated.size()==4 && ((ItemStack)updated.get(2)).item==cu && ((ItemStack)updated.get(3)).item==n);
  check(ieLists.getInput()[1]==live && explicit.size()==2);
  check(NexusCraftingSync.synchronize(m)==0);
  ItemStack taggedChoice=new ItemStack(oldOre,1,0);taggedChoice.tagged=true;
  ArrayList<ItemStack> invalid=new ArrayList<ItemStack>();invalid.add(taggedChoice);invalid.add(new ItemStack(oldOre,1,2));
  blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList limited=new blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList(new ItemStack(block,1,0),invalid);
  recipes.add(limited);check(NexusCraftingSync.synchronize(m.restrict(true,false))==0 && limited.getInput()[0]==invalid);
  check(NexusCraftingSync.synchronize(m)==1 && ((ArrayList<?>)limited.getInput()[0]).size()==3);
  ArrayList<ItemStack> shapeOptions=new ArrayList<ItemStack>();shapeOptions.add(new ItemStack(oldIngot,1,2));
  ArrayList<ItemStack> looseOptions=new ArrayList<ItemStack>();looseOptions.add(new ItemStack(oldOre,1,0));
  ShapedOreRecipe plainShape=new ShapedOreRecipe(new ItemStack(block,1,0),shapeOptions,live);
  ShapelessOreRecipe plainLoose=new ShapelessOreRecipe(new ItemStack(block,1,0),looseOptions,live);
  recipes.add(plainShape);recipes.add(plainLoose);
  check(NexusCraftingSync.synchronize(m)==2);
  check(plainShape.getInput()[0]!=shapeOptions && ((ArrayList<?>)plainShape.getInput()[0]).size()==2 && ((ItemStack)((ArrayList<?>)plainShape.getInput()[0]).get(1)).item==n && plainShape.getInput()[1]==live);
  check(plainLoose.getInput().get(0)!=looseOptions && ((ArrayList<?>)plainLoose.getInput().get(0)).size()==2 && ((ItemStack)((ArrayList<?>)plainLoose.getInput().get(0)).get(1)).item==cu && plainLoose.getInput().get(1)==live);
  check(shapeOptions.size()==1 && looseOptions.size()==1 && NexusCraftingSync.synchronize(m)==0);

 }
}
