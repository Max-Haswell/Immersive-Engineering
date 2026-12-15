import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import net.minecraft.item.*;import java.util.*;
public class NexusBlueprintSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  Item ore=new Item(),metal=new Item(),cu=new Item(),pb=new Item(),n=new Item(),other=new Item();NexusStackMapping m=new NexusStackMapping(ore,metal,cu,pb,n);
  BlueprintCraftingRecipe r=new BlueprintCraftingRecipe(new ItemStack(metal,3,2),new Object[]{new ItemStack(metal,1,0),new ItemStack(ore,2,2),new ItemStack(other,1,0)});
  BlueprintCraftingRecipe tagged=new BlueprintCraftingRecipe(new ItemStack(metal,1,0),new Object[]{new ItemStack(other,1,0)});tagged.output.tagged=true;
  BlueprintCraftingRecipe.recipeList.put("components",r);BlueprintCraftingRecipe.recipeList.put("components",tagged);
  check(NexusBlueprintSync.synchronize(null)==0 && NexusBlueprintSync.synchronize(m)==1);
  BlueprintCraftingRecipe o=BlueprintCraftingRecipe.recipeList.get("components").get(0);
  check(o!=r && o.output.item==n && o.output.meta==2 && o.output.stackSize==3 && o.inputs[0] instanceof ArrayList);
  check(((ItemStack)((ArrayList<?>)o.inputs[0]).get(0)).item==metal && ((ItemStack)((ArrayList<?>)o.inputs[0]).get(1)).item==n);
  check(o.inputs[1]==r.inputs[1] && ((ItemStack)o.inputs[1]).stackSize==2 && BlueprintCraftingRecipe.recipeList.get("components").get(1)==tagged);
  check(NexusBlueprintSync.synchronize(m)==0);
  ArrayList<ItemStack> local=new ArrayList<ItemStack>();local.add(new ItemStack(ore,1,2));
  BlueprintCraftingRecipe listRecipe=new BlueprintCraftingRecipe(new ItemStack(other,1,0),new Object[]{local});BlueprintCraftingRecipe.recipeList.put("components",listRecipe);
  check(NexusBlueprintSync.synchronize(m.restrict(true,false))==0 && NexusBlueprintSync.synchronize(m)==1);
  BlueprintCraftingRecipe result=BlueprintCraftingRecipe.recipeList.get("components").get(2);
  check(result.inputs[0]!=local && ((ArrayList<?>)result.inputs[0]).size()==2 && ((ItemStack)((ArrayList<?>)result.inputs[0]).get(1)).item==pb && local.size()==1);
  check(NexusBlueprintSync.synchronize(m)==0);
 }
}
