import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.item.ItemStack;

public class ArcRecipeMatchingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Object inputType=new Object(),a=new Object(),b=new Object();
  ItemStack input=new ItemStack(inputType),one=new ItemStack(a,1,0),two=new ItemStack(b,1,0);
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe first=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,new ItemStack(a),new ItemStack(b),new ItemStack(b));
  ArcFurnaceRecipe second=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,new ItemStack(a),new ItemStack(b));
  ItemStack[] supplies={one,two};
  check(!first.matches(input,supplies));check(one.stackSize==1 && two.stackSize==1);
  check(ArcFurnaceRecipe.findRecipe(input,supplies)==second);check(one.stackSize==1 && two.stackSize==1);
  check(ArcFurnaceRecipe.findRecipe(input,supplies)==second && one.stackSize==1 && two.stackSize==1);
  ArcFurnaceRecipe mixed=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,new ItemStack(a,2,0),new ItemStack(a));
  ItemStack[] split={new ItemStack(a,2,0),new ItemStack(a)};
  check(mixed.matches(input,split));check(split[0].stackSize==2 && split[1].stackSize==1);
  check(!mixed.matches(input,new ItemStack[]{new ItemStack(a,2,0)}));
  check(!mixed.matches(input,null) && !mixed.matches(null,split));
  ArcFurnaceRecipe invalid=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,new ItemStack(a));
  invalid.additives[0]=null;
  check(!invalid.matches(input,new ItemStack[0]));check(!invalid.matches(input,supplies));
  ArcFurnaceRecipe invalidCount=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,new ItemStack(a,0,0));
  check(!invalidCount.matches(input,supplies));
  ItemStack empty=input.copy();empty.stackSize=0;check(!second.matches(empty,supplies));
  java.util.ArrayList<ItemStack> either=new java.util.ArrayList<ItemStack>();either.add(new ItemStack(a));either.add(new ItemStack(b));
  ArcFurnaceRecipe overlapping=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,either,new ItemStack(a));
  check(overlapping.matches(input,supplies));
  int[] allocation=blusunrize.immersiveengineering.api.crafting.ArcAdditiveAllocation.plan(overlapping.additives,supplies);
  check(allocation!=null && allocation[0]==1 && allocation[1]==1 && one.stackSize==1 && two.stackSize==1);
  check(!overlapping.matches(input,new ItemStack[]{one}));
  ArcFurnaceRecipe several=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10,either,new ItemStack(a,2,0));
  ItemStack[] larger={new ItemStack(a,2,0),new ItemStack(b)};
  check(several.matches(input,larger));allocation=blusunrize.immersiveengineering.api.crafting.ArcAdditiveAllocation.plan(several.additives,larger);
  check(allocation!=null && allocation[0]==2 && allocation[1]==1);
  ArcFurnaceRecipe noAdd=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10);
  check(noAdd.matches(input,new ItemStack[0]));
  ArcFurnaceRecipe.recipeList.clear();
  ArcFurnaceRecipe many=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),new ItemStack(inputType,2,0),null,10,10);
  ArcFurnaceRecipe oneInput=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),new ItemStack(inputType,1,0),null,10,10);
  check(!many.matches(input,new ItemStack[0]) && ArcFurnaceRecipe.findRecipe(input,new ItemStack[0])==oneInput);
  check(many.matches(new ItemStack(inputType,2,0),new ItemStack[0]));
  ArcFurnaceRecipe free=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),new ItemStack(inputType,0,0),null,10,10);
  check(!free.matches(input,new ItemStack[0]));

 }
}
