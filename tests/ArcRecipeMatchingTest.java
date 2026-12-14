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
  ArcFurnaceRecipe noAdd=ArcFurnaceRecipe.addRecipe(new ItemStack(new Object()),input,null,10,10);
  check(noAdd.matches(input,new ItemStack[0]));
 }
}
