import blusunrize.immersiveengineering.common.util.compat.ThermalBottlingRecipes;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;

public class ThermalBottlingRecipesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void recipe(Block in,int meta,Block out,int outMeta,Fluid fluid,int amount){
  BottlingMachineRecipe r=BottlingMachineRecipe.findRecipe(new ItemStack(in,1,meta),new FluidStack(fluid,amount));
  check(r!=null && r.output.getItem()==out && r.output.getItemDamage()==outMeta && r.fluid.amount==amount);
  check(BottlingMachineRecipe.findRecipe(new ItemStack(in,1,meta),new FluidStack(fluid,amount-1))==null);
 }
 public static void main(String[] args){
  Block flux=new Block(),item=new Block(),frame=new Block(),light=new Block();
  Fluid red=new Fluid(),glow=new Fluid(),cryo=new Fluid(),ender=new Fluid();
  GameRegistry.blocks.put("ThermalDynamics:ThermalDynamics_0",flux);
  GameRegistry.blocks.put("ThermalExpansion:Frame",frame);
  FluidRegistry.fluids.put("redstone",red);
  check(ThermalBottlingRecipes.registerDynamics()==2);
  check(ThermalBottlingRecipes.registerExpansion()==2);
  GameRegistry.blocks.put("ThermalDynamics:ThermalDynamics_32",item);
  GameRegistry.blocks.put("ThermalExpansion:Light",light);
  FluidRegistry.fluids.put("glowstone",glow);FluidRegistry.fluids.put("cryotheum",cryo);FluidRegistry.fluids.put("ender",ender);
  light.hasItem=false;check(ThermalBottlingRecipes.registerExpansion()==1);light.hasItem=true;
  check(ThermalBottlingRecipes.registerExpansion()==1 && ThermalBottlingRecipes.registerDynamics()==5);
  check(BottlingMachineRecipe.recipes.size()==11);
  recipe(flux,3,flux,2,red,200);recipe(flux,5,flux,4,red,200);recipe(flux,7,flux,6,cryo,500);
  recipe(item,0,item,2,glow,200);recipe(item,1,item,3,glow,200);recipe(item,0,item,6,red,200);recipe(item,1,item,7,red,200);
  recipe(frame,6,frame,7,red,4000);recipe(frame,8,frame,9,red,4000);recipe(frame,10,frame,11,ender,1000);recipe(frame,12,light,0,glow,500);
  check(ThermalBottlingRecipes.registerDynamics()==0 && ThermalBottlingRecipes.registerExpansion()==0);
  BottlingMachineRecipe.recipes.clear();Block other=new Block();
  BottlingMachineRecipe.addRecipe(new ItemStack(other),new ItemStack(flux,1,3),new FluidStack(red,100));
  check(ThermalBottlingRecipes.registerDynamics()==6);
  check(BottlingMachineRecipe.findRecipe(new ItemStack(flux,1,3),new FluidStack(red,200)).output.getItem()==other);
 }
}
