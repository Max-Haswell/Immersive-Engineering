import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import net.minecraft.item.*;import net.minecraft.item.crafting.*;import net.minecraftforge.oredict.*;import java.util.*;
public class NexusVanillaCraftingSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static class Custom extends ShapelessRecipes {Custom(ItemStack out,List<ItemStack> inputs){super(out,inputs);}}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),cu=new Item(),pb=new Item(),n=new Item(),block=new Item();NexusStackMapping m=new NexusStackMapping(oldOre,oldIngot,cu,pb,n);
  List<Object> list=CraftingManager.getInstance().list;
  ShapedRecipes pack=new ShapedRecipes(2,2,new ItemStack[]{new ItemStack(oldIngot,1,0),null,new ItemStack(block,1,3),new ItemStack(oldIngot,1,2)},new ItemStack(block,1,0));
  ShapelessRecipes unpack=new ShapelessRecipes(new ItemStack(oldIngot,9,2),Arrays.asList(new ItemStack(block,1,2)));
  ItemStack tagged=new ItemStack(oldIngot,1,0);tagged.tagged=true;ShapelessRecipes unsafe=new ShapelessRecipes(tagged,Arrays.asList(new ItemStack(block,1,0)));
  Custom custom=new Custom(new ItemStack(oldIngot,1,0),Arrays.asList(new ItemStack(block,1,0)));
  ShapedRecipes nbtCopy=new ShapedRecipes(1,1,new ItemStack[]{new ItemStack(oldIngot,1,0)},new ItemStack(block,1,0)).copyNBT();
  list.add(pack);list.add(unpack);list.add(unsafe);list.add(custom);list.add(nbtCopy);
  check(NexusVanillaCraftingSync.synchronize(null)==0 && NexusVanillaCraftingSync.synchronize(m)==2);
  ShapelessOreRecipe u=(ShapelessOreRecipe)list.get(1);
  ShapedOreRecipe p=(ShapedOreRecipe)list.get(0);
  check(p.getInput().length==4 && p.getInput()[1]==null && ((ItemStack)p.getInput()[2]).item==block);
  check(((ItemStack)((ArrayList<?>)p.getInput()[0]).get(0)).item==oldIngot && ((ItemStack)((ArrayList<?>)p.getInput()[0]).get(1)).item==n);
  check(((ItemStack)((ArrayList<?>)p.getInput()[3]).get(1)).meta==2 && list.get(4)==nbtCopy);
  check(u.getRecipeOutput().item==n && u.getRecipeOutput().meta==2 && u.getRecipeOutput().stackSize==9);
  check(list.get(2)==unsafe && list.get(3)==custom && NexusVanillaCraftingSync.synchronize(m)==0);
 }
}
