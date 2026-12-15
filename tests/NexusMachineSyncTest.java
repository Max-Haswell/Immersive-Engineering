import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.api.crafting.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import net.minecraft.item.*;import net.minecraftforge.fluids.FluidStack;import java.util.*;
public class NexusMachineSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static class CustomCrusher extends CrusherRecipe {CustomCrusher(ItemStack out,Object in){super(out,in,123);}}
 public static void main(String[] args){
  Item ore=new Item(),metal=new Item(),cu=new Item(),pb=new Item(),nexus=new Item(),plain=new Item();
  NexusStackMapping m=new NexusStackMapping(ore,metal,cu,pb,nexus);FluidStack fluid=new FluidStack(250);
  CrusherRecipe crusher=new CrusherRecipe(new ItemStack(metal,2,0),new ItemStack(ore,1,0),6000);
  crusher.secondaryOutput=new ItemStack[]{new ItemStack(metal,1,2),new ItemStack(plain,2,3)};crusher.secondaryChance=new float[]{.1f,.7f};CrusherRecipe.recipeList.add(crusher);
  CrusherRecipe custom=new CustomCrusher(new ItemStack(metal,1,0),new ItemStack(ore,1,0));CrusherRecipe.recipeList.add(custom);
  CokeOvenRecipe coke=new CokeOvenRecipe(new ItemStack(metal,1,2),new ItemStack(ore,1,2),200,42);CokeOvenRecipe.recipeList.add(coke);
  BlastFurnaceRecipe blast=new BlastFurnaceRecipe(new ItemStack(metal,3,2),new ItemStack(ore,1,0),300,new ItemStack(metal,1,0));BlastFurnaceRecipe.recipeList.add(blast);
  BottlingMachineRecipe bottle=new BottlingMachineRecipe(new ItemStack(metal,1,0),new ItemStack(ore,1,0),fluid);BottlingMachineRecipe.recipeList.add(bottle);
  DieselHandler.SqueezerRecipe squeeze=new DieselHandler.SqueezerRecipe(new ItemStack(ore,1,0),80,fluid,new ItemStack(metal,1,0));DieselHandler.squeezerList.add(squeeze);
  DieselHandler.FermenterRecipe ferment=new DieselHandler.FermenterRecipe(new ItemStack(ore,2,2),120,fluid,new ItemStack(metal,1,2));DieselHandler.fermenterList.add(ferment);
  check(NexusMachineSync.synchronize(null)==0 && NexusMachineSync.synchronize(m)==6);
  CrusherRecipe c=CrusherRecipe.recipeList.get(0);check(c!=crusher && c.energy==6000 && c.output.item==nexus && c.output.stackSize==2 && c.secondaryOutput[0].item==nexus && c.secondaryOutput[0].meta==2 && c.secondaryChance[0]==.1f && c.secondaryChance[1]==.7f && c.secondaryChance!=crusher.secondaryChance && c.input instanceof ArrayList);
  check(CrusherRecipe.recipeList.get(1)==custom);
  CokeOvenRecipe k=CokeOvenRecipe.recipeList.get(0);check(k.output.item==nexus && k.output.meta==2 && k.time==200 && k.creosoteOutput==42 && k.input instanceof ArrayList);
  BlastFurnaceRecipe b=BlastFurnaceRecipe.recipeList.get(0);check(b.output.stackSize==3 && b.output.meta==2 && b.slag.item==nexus && b.time==300);
  BottlingMachineRecipe t=BottlingMachineRecipe.recipeList.get(0);check(t.fluidInput==fluid && t.output.item==nexus && t.input instanceof ArrayList);
  check(DieselHandler.squeezerList.get(0).time==80 && DieselHandler.squeezerList.get(0).fluid==fluid && DieselHandler.squeezerList.get(0).input instanceof ArrayList);
  check(DieselHandler.fermenterList.get(0).time==120 && DieselHandler.fermenterList.get(0).fluid==fluid && DieselHandler.fermenterList.get(0).input==ferment.input && ((ItemStack)ferment.input).stackSize==2);
  check(NexusMachineSync.synchronize(m)==0);
  ItemStack tagged=new ItemStack(metal,1,0);tagged.tagged=true;CokeOvenRecipe unsafe=new CokeOvenRecipe(tagged,new ItemStack(plain,1,0),20,20);CokeOvenRecipe.recipeList.add(unsafe);
  check(NexusMachineSync.synchronize(m)==0 && CokeOvenRecipe.recipeList.get(1)==unsafe);
  ArrayList<ItemStack> local=new ArrayList<ItemStack>();local.add(new ItemStack(ore,1,0));local.add(new ItemStack(plain,1,0));
  CokeOvenRecipe fromList=new CokeOvenRecipe(new ItemStack(plain,1,0),local,300,7);CokeOvenRecipe.recipeList.add(fromList);
  net.minecraftforge.oredict.OreDictionary.registerOre("liveMachineTest",new ItemStack(ore,1,0));
  java.util.List<ItemStack> live=net.minecraftforge.oredict.OreDictionary.getOres("liveMachineTest");
  CokeOvenRecipe fromLive=new CokeOvenRecipe(new ItemStack(plain,1,0),live,301,7);CokeOvenRecipe.recipeList.add(fromLive);
  check(NexusMachineSync.synchronize(m)==1);
  CokeOvenRecipe adjusted=CokeOvenRecipe.recipeList.get(2);
  check(adjusted.input!=local && ((ArrayList<?>)adjusted.input).size()==3 && ((ItemStack)((ArrayList<?>)adjusted.input).get(2)).item==cu && local.size()==2);
  check(CokeOvenRecipe.recipeList.get(3)==fromLive && live.size()==1 && NexusMachineSync.synchronize(m)==0);
 }
}
