import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusBlueprintSync;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusStackMapping;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class NexusBlueprintRealTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),copper=new Item(),lead=new Item(),ingot=new Item(),result=new Item();
  NexusStackMapping mapping=new NexusStackMapping(oldOre,oldIngot,copper,lead,ingot);
  BlueprintCraftingRecipe.addRecipe("nexus",new ItemStack(result),new ItemStack(oldIngot,3,2));
  check(NexusBlueprintSync.synchronize(mapping)==1);
  BlueprintCraftingRecipe recipe=BlueprintCraftingRecipe.findRecipes("nexus")[0];
  check(recipe.inputs.length==3);
  ArrayList<?> display=(ArrayList<?>)recipe.getFormattedInputs().get(0);
  check(recipe.getFormattedInputs().size()==1 && display.size()==2 && ((ItemStack)display.get(0)).stackSize==3 && ((ItemStack)display.get(1)).stackSize==3);
  ItemStack[] mixed={new ItemStack(oldIngot,1,2),new ItemStack(ingot,2,2)};
  check(recipe.getMaxCrafted(mixed)==1);recipe.consumeInputs(mixed,1);check(mixed[0]==null && mixed[1]==null);
  check(recipe.getMaxCrafted(new ItemStack[]{new ItemStack(ingot,2,2)})==0);
  check(NexusBlueprintSync.synchronize(mapping)==0);
 }
}
