import blusunrize.immersiveengineering.common.util.compat.EtFuturumSpongeRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.*;
public class EtFuturumSpongeRecipeTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  check(EtFuturumSpongeRecipe.register()==0);
  Object item=new Object();GameRegistry.sponge=new ItemStack(item);Fluid water=FluidRegistry.WATER;FluidRegistry.WATER=null;
  check(EtFuturumSpongeRecipe.register()==0);FluidRegistry.WATER=water;
  check(EtFuturumSpongeRecipe.register()==2 && BottlingMachineRecipe.recipes.size()==2);
  for(Object dry:new Object[]{item,Blocks.sponge}) {
   BottlingMachineRecipe r=BottlingMachineRecipe.findRecipe(new ItemStack(dry),new FluidStack(water,1000));
   check(r!=null && r.output.getItem()==item && r.output.getItemDamage()==1 && r.fluid.amount==1000);
   check(BottlingMachineRecipe.findRecipe(new ItemStack(dry),new FluidStack(water,999))==null);
   check(BottlingMachineRecipe.findRecipe(new ItemStack(dry),new FluidStack(new Fluid(),1000))==null);
  }
  check(BottlingMachineRecipe.findRecipe(new ItemStack(item,1,1),new FluidStack(water,1000))==null);
  check(EtFuturumSpongeRecipe.register()==0 && BottlingMachineRecipe.recipes.size()==2);
  BottlingMachineRecipe.recipes.clear();Object alternative=new Object();
  BottlingMachineRecipe.addRecipe(new ItemStack(alternative),new ItemStack(item),new FluidStack(water,500));
  check(EtFuturumSpongeRecipe.register()==1 && BottlingMachineRecipe.recipes.size()==2);
  check(BottlingMachineRecipe.findRecipe(new ItemStack(item),new FluidStack(water,1000)).output.getItem()==alternative);
  GameRegistry.sponge=new ItemStack(item,1,1);BottlingMachineRecipe.recipes.clear();check(EtFuturumSpongeRecipe.register()==0);

 }
}
