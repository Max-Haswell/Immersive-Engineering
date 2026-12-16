import blusunrize.immersiveengineering.api.energy.DieselHandler;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;
public class DieselProcessingSafetyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Object seed=new Object(), item=new Object(), other=new Object(); Fluid water=new Fluid(), oil=new Fluid();
  ItemStack in=new ItemStack(seed), out=new ItemStack(item), existing=out.copy(); FluidStack fluid=new FluidStack(water,100);
  check(DieselHandler.validProcessingRecipe(in,80,fluid,out));
  check(!DieselHandler.validProcessingRecipe(in,0,fluid,out));
  check(!DieselHandler.validProcessingRecipe(in,80,null,null));
  check(!DieselHandler.validProcessingRecipe(in,80,new FluidStack(water,0),out));
  out.stackSize=0;check(!DieselHandler.validProcessingRecipe(in,80,fluid,out));out.stackSize=1;
  check(DieselHandler.canFitProcessingOutputs(null,out,null,fluid,100));
  check(!DieselHandler.canFitProcessingOutputs(null,out,null,fluid,99));
  check(!DieselHandler.canFitProcessingOutputs(new ItemStack(other),out,null,fluid,100));
  existing.tag=1;check(!DieselHandler.canFitProcessingOutputs(existing,out,null,fluid,100));existing.tag=0;
  existing.damage=1;check(!DieselHandler.canFitProcessingOutputs(existing,out,null,fluid,100));existing.damage=0;
  existing.limit=16;existing.stackSize=16;check(!DieselHandler.canFitProcessingOutputs(existing,out,null,fluid,100));
  existing.stackSize=15;check(DieselHandler.canFitProcessingOutputs(existing,out,null,fluid,100));
  existing.limit=64;existing.stackSize=3;existing.sizeThreshold=5;
  check(DieselHandler.maxProcessingBatch(existing,out,9)==2);
  existing.stackSize=5;check(!DieselHandler.canFitProcessingOutputs(existing,out,null,fluid,100));
  out.sizeThreshold=3;out.stackSize=1;check(DieselHandler.maxProcessingBatch(null,out,9)==3);
  out.sizeThreshold=0;check(DieselHandler.maxProcessingBatch(null,out,Integer.MAX_VALUE)==9);
  check(DieselHandler.maxProcessingBatch(null,null,9)==9);
  check(!DieselHandler.canFitProcessingOutputs(null,out,new FluidStack(oil,1),fluid,1000));
  check(!DieselHandler.canFitProcessingOutputs(null,out,new FluidStack(water,Integer.MAX_VALUE),fluid,Integer.MAX_VALUE));
  check(DieselHandler.canFitProcessingOutputs(null,out,new FluidStack(water,100),null,100));
  DieselHandler.squeezerList.clear(); DieselHandler.fermenterList.clear();
  DieselHandler.addSqueezerRecipe(in,0,fluid,out);DieselHandler.addSqueezerRecipe(in,80,fluid,out);
  DieselHandler.addFermenterRecipe(in,0,fluid,out);DieselHandler.addFermenterRecipe(in,80,fluid,out);
  check(DieselHandler.findSqueezerRecipe(in).time==80 && DieselHandler.findFermenterRecipe(in).time==80);
  in.stackSize=0;check(DieselHandler.findSqueezerRecipe(in)==null && DieselHandler.findFermenterRecipe(in)==null);
 }
}
