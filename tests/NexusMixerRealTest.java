import java.util.ArrayList;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusMixerSync;
import blusunrize.immersiveengineering.common.util.compat.haswellnexus.NexusStackMapping;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class NexusMixerRealTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  Item ore=new Item(),metal=new Item(),copper=new Item(),lead=new Item(),ingot=new Item();
  FluidStack water=new FluidStack("water",100,""),out=new FluidStack("mixed",80,"");
  MixerRecipe recipe=MixerRecipe.addRecipe(out,water,new Object[]{new ItemStack(metal,3,2),new ItemStack(ore,2,0)},1200);
  NexusStackMapping map=new NexusStackMapping(ore,metal,copper,lead,ingot);
  ItemStack[] mixed={new ItemStack(metal,1,2),new ItemStack(ingot,2,2),new ItemStack(ore,1,0),new ItemStack(copper,1,0)};
  check(recipe.plan(water,mixed)==null && NexusMixerSync.synchronize(null)==0);
  check(NexusMixerSync.synchronize(map)==1 && MixerRecipe.getRecipes().get(0)==recipe);
  int[] plan=recipe.plan(water,mixed);check(plan!=null && plan[0]==1 && plan[1]==2 && plan[2]==1 && plan[3]==1);
  check(recipe.getEnergy()==1200 && recipe.getFluidInput().amount==100 && recipe.getFluidOutput().amount==80);
  check(recipe.plan(water,new ItemStack[]{new ItemStack(ingot,2,2),new ItemStack(copper,2,0)})==null);
  check(recipe.plan(water,new ItemStack[]{new ItemStack(ingot,3,0),new ItemStack(copper,2,0)})==null);
  check(recipe.acceptsIngredient(new ItemStack(ingot,1,2)) && !recipe.acceptsIngredient(new ItemStack(ingot,1,0)));
  Object[] display=recipe.getIngredients();ArrayList<?> options=(ArrayList<?>)display[0];
  check(options.size()==2 && ((ItemStack)options.get(0)).stackSize==3 && ((ItemStack)options.get(1)).stackSize==3);
  ((ItemStack)options.get(1)).setItemDamage(0);options.clear();
  check(recipe.acceptsIngredient(new ItemStack(ingot,1,2)) && !recipe.acceptsIngredient(new ItemStack(ingot,1,0)));
  check(NexusMixerSync.synchronize(map)==0);
  MixerRecipe tin=MixerRecipe.addRecipe(out,water,new Object[]{new ItemStack(metal,2,1)},300);
  check(NexusMixerSync.synchronize(map)==0 && tin.getIngredients()[0] instanceof ItemStack);
  MixerRecipe restricted=MixerRecipe.addRecipe(out,water,new Object[]{new ItemStack(ore,2,0),new ItemStack(ore,1,2)},350);
  check(NexusMixerSync.synchronize(map.restrict(false,true))==1);
  Object[] selective=restricted.getIngredients();check(selective[0] instanceof ItemStack && selective[1] instanceof ArrayList);
  check(restricted.plan(water,new ItemStack[]{new ItemStack(copper,2,0),new ItemStack(lead,1,0)})==null);
  check(restricted.plan(water,new ItemStack[]{new ItemStack(ore,2,0),new ItemStack(lead,1,0)})!=null);
  ItemStack tagged=new ItemStack(metal,1,0);tagged.stackTagCompound=new net.minecraft.nbt.NBTTagCompound();
  MixerRecipe nbt=MixerRecipe.addRecipe(out,water,new Object[]{tagged},400);
  check(NexusMixerSync.synchronize(map)==1 && nbt.getIngredients()[0] instanceof ItemStack);
  check(restricted.plan(water,new ItemStack[]{new ItemStack(copper,2,0),new ItemStack(lead,1,0)})!=null);

 }
}
