import java.util.*;import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;import blusunrize.immersiveengineering.common.IEContent;import blusunrize.immersiveengineering.common.crafting.DynamicPressPacking;import net.minecraft.item.*;import net.minecraft.item.crafting.*;import net.minecraft.world.World;import net.minecraftforge.oredict.*;
public class DynamicPressPackingTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static ItemStack s(Item i,int n){return new ItemStack(i,n,0);}static ItemStack m(int n){return new ItemStack(IEContent.itemMold,1,n);}
 public static void main(String[] args){
  World world=new World();Item unit=new Item(),block=new Item(),other=new Item();ItemStack one=s(unit,1),packed=s(block,1);
  List<IRecipe> recipes=CraftingManager.getInstance().recipes;recipes.add(new ShapedOreRecipe(one,packed,9));recipes.add(new ShapelessRecipes(packed,s(unit,9),1));
  MetalPressRecipe r=DynamicPressPacking.find(world,m(6),one,false);check(r!=null && r.inputSize==9 && r.output.item==block && r.energy==3200 && one.stackSize==1);
  check(DynamicPressPacking.find(world,m(6),one,true)==null);one.stackSize=9;check(DynamicPressPacking.find(world,m(6),one,true)!=null);
  r=DynamicPressPacking.find(world,m(7),packed,true);check(r!=null && r.output.item==unit && r.output.stackSize==9 && r.inputSize==1);
  recipes.clear();check(DynamicPressPacking.find(world,m(6),one,false)==null); // no stale cache
  recipes.add(new ShapedRecipes(one,packed,4));one.stackSize=4;check(DynamicPressPacking.find(world,m(5),one,true)!=null);
  check(DynamicPressPacking.find(world,m(6),one,false)==null && DynamicPressPacking.find(null,m(5),one,false)==null);
  check(DynamicPressPacking.find(world,m(3),one,false)==null && DynamicPressPacking.find(world,s(other,1),one,false)==null);
  ItemStack tagged=m(5);tagged.tag=1;check(DynamicPressPacking.find(world,tagged,one,false)==null);
  one.limit=1;check(DynamicPressPacking.find(world,m(5),one,false)==null);one.limit=64;
  unit.container=true;check(DynamicPressPacking.find(world,m(5),one,false)==null);unit.container=false;
  recipes.clear();recipes.add(new ShapedRecipes(packed,s(unit,4),1));recipes.add(new ShapedRecipes(s(unit,1),s(other,1),4));
  check(DynamicPressPacking.find(world,m(7),packed,false)==null); // fails reverse
  recipes.set(1,new ShapedRecipes(s(unit,1),s(block,2),4));check(DynamicPressPacking.find(world,m(7),packed,false)==null); // no multiplication exploit
  recipes.set(1,new ShapedRecipes(s(unit,1),packed,4));check(DynamicPressPacking.find(world,m(7),packed,false)!=null);
  ItemStack taggedBlock=s(block,1);taggedBlock.tag=7;recipes.set(0,new ShapedRecipes(taggedBlock,s(unit,4),1));
  check(DynamicPressPacking.find(world,m(7),taggedBlock,false)==null); // reverse NBT differs
  recipes.set(0,new ShapedRecipes(packed,s(unit,4),1));
  recipes.add(0,new ShapedRecipes(packed,s(unit,4),1){});check(DynamicPressPacking.find(world,m(7),packed,false)==null); // unknown first match
  MetalPressRecipe prior=new MetalPressRecipe(s(other,1),one.copy(),m(5),10).setInputSize(5);MetalPressRecipe.registered=prior;
  check(DynamicPressPacking.findAfterRegistered(world,m(5),one,false)==prior && DynamicPressPacking.findAfterRegistered(world,m(5),one,true)==null);
 }
}
