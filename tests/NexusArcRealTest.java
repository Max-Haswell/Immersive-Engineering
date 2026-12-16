import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusArcSync;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusStackMapping;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class NexusArcRealTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args) {
  Item oldOre=new Item(),oldMetal=new Item(),copper=new Item(),lead=new Item(),ingot=new Item(),product=new Item();
  NexusStackMapping mapping=new NexusStackMapping(oldOre,oldMetal,copper,lead,ingot);
  ArcFurnaceRecipe recipe=ArcFurnaceRecipe.addRecipe(new ItemStack(product),new ItemStack(oldOre,3,2),null,200,256);
  ItemStack original=new ItemStack(oldOre,3,2),alt=new ItemStack(lead,3,0);
  check(NexusArcSync.synchronize(null)==0 && recipe.matches(original,new ItemStack[0]) && !recipe.matches(alt,new ItemStack[0]));
  check(NexusArcSync.synchronize(mapping)==1);
  ArcFurnaceRecipe adapted=ArcFurnaceRecipe.recipeList.get(0);
  check(adapted!=recipe && adapted.getInputSize()==3 && adapted.time==200 && adapted.energyPerTick==256);
  check(adapted.matches(original,new ItemStack[0]) && adapted.matches(alt,new ItemStack[0]));
  check(!adapted.matches(new ItemStack(lead,2,0),new ItemStack[0]) && !adapted.matches(new ItemStack(copper,3,0),new ItemStack[0]));
  ArrayList<?> display=(ArrayList<?>)adapted.input;
  check(((ItemStack)display.get(0)).stackSize==3 && ((ItemStack)display.get(1)).stackSize==3);
  check(NexusArcSync.synchronize(mapping)==0);
  ArcFurnaceRecipe disabled=ArcFurnaceRecipe.addRecipe(new ItemStack(product),new ItemStack(oldMetal,2,0),null,10,20);
  check(NexusArcSync.synchronize(mapping.restrict(false,true))==0 && disabled.input instanceof ItemStack);
  check(NexusArcSync.synchronize(mapping)==1 && ArcFurnaceRecipe.recipeList.get(1).getInputSize()==2);
  ItemStack tagged=new ItemStack(oldMetal,2,2);tagged.stackTagCompound=new net.minecraft.nbt.NBTTagCompound();
  ArcFurnaceRecipe taggedRecipe=ArcFurnaceRecipe.addRecipe(new ItemStack(product),tagged,null,10,20);
  check(NexusArcSync.synchronize(mapping)==0 && ArcFurnaceRecipe.recipeList.get(2)==taggedRecipe);
  ArcFurnaceRecipe additive=ArcFurnaceRecipe.addRecipe(new ItemStack(product),new ItemStack(product),null,100,400,new ItemStack(oldMetal,3,2));
  check(NexusArcSync.synchronize(mapping)==1);
  ArcFurnaceRecipe expanded=ArcFurnaceRecipe.recipeList.get(3);
  check(expanded!=additive && expanded.getAdditiveSize(0)==3 && expanded.time==100 && expanded.energyPerTick==400);
  ItemStack[] parts={new ItemStack(oldMetal,1,2),new ItemStack(ingot,2,2)};
  check(expanded.matches(new ItemStack(product),parts));
  int[] plan=expanded.planAdditives(parts);check(plan!=null && plan[0]==1 && plan[1]==2);
  check(!expanded.matches(new ItemStack(product),new ItemStack[]{new ItemStack(ingot,2,2)}));
  check(!expanded.matches(new ItemStack(product),new ItemStack[]{new ItemStack(ingot,3,0)}));
  ArrayList<?> shown=(ArrayList<?>)expanded.additives[0];
  check(((ItemStack)shown.get(0)).stackSize==3 && ((ItemStack)shown.get(1)).stackSize==3);
  check(NexusArcSync.synchronize(mapping)==0);

 }
}
