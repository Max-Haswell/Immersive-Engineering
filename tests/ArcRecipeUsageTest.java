import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.client.nei.ArcRecipeUsage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ArcRecipeUsageTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  Item input=new Item(),copper=new Item(),nexus=new Item(),other=new Item();
  ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();alternatives.add(new ItemStack(copper,1,0));alternatives.add(new ItemStack(nexus,1,0));
  ArcFurnaceRecipe recipe=new ArcFurnaceRecipe(new ItemStack(other),new ItemStack(input),null,100,256,alternatives,new ItemStack(copper),new ItemStack(copper));
  check(ArcRecipeUsage.matches(recipe,new ItemStack(input)));
  check(ArcRecipeUsage.matches(recipe,new ItemStack(copper)) && ArcRecipeUsage.matches(recipe,new ItemStack(nexus)));
  check(!ArcRecipeUsage.matches(recipe,new ItemStack(other)) && !ArcRecipeUsage.matches(recipe,null));
  check(!ArcRecipeUsage.matches(null,new ItemStack(input)));
 }
}
