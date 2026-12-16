import blusunrize.immersiveengineering.common.blocks.metal.ProcessingFluidOutput;
import net.minecraftforge.fluids.*;
public class ProcessingFluidOutputTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Receiver implements ProcessingFluidOutput.Receiver {
  FluidTank tank; ProcessingFluidOutput output; boolean valid=true,mutate=false,throwExecute=false,reenter=false;
  int sim=50,actual=50,calls=0; Object tag;
  public boolean valid(){return valid;}
  public int fill(FluidStack stack,boolean execute){
   calls++;tag=stack.tag;
   if(reenter)check(output.transfer(tank,this,1)==0);
   if(!execute && mutate)tank.drain(1,true);
   if(execute && throwExecute)throw new RuntimeException();
   return execute?actual:sim;
  }
 }
 public static void main(String[] args){
  FluidTank tank=new FluidTank(1000);FluidStack f=new FluidStack(new Fluid(),100);f.tag="potion";tank.setFluid(f);
  ProcessingFluidOutput output=new ProcessingFluidOutput();Receiver r=new Receiver();r.tank=tank;r.output=output;r.reenter=true;
  r.sim=150;check(output.transfer(tank,r,80)==0 && tank.getFluid().amount==100);
  r.sim=-1;check(output.transfer(tank,r,80)==0 && tank.getFluid().amount==100);
  r.sim=60;r.actual=20;check(output.transfer(tank,r,80)==20 && tank.getFluid().amount==80 && "potion".equals(r.tag));
  r.valid=false;int calls=r.calls;check(output.transfer(tank,r,80)==0 && r.calls==calls);r.valid=true;
  r.mutate=true;check(output.transfer(tank,r,80)==0 && tank.getFluid().amount==79);r.mutate=false;
  r.sim=40;r.throwExecute=true;check(output.transfer(tank,r,80)==40 && tank.getFluid().amount==39);r.throwExecute=false;
  r.sim=20;r.actual=21;check(output.transfer(tank,r,80)==20 && tank.getFluid().amount==19);
  r.sim=30;check(output.transfer(tank,r,80)==0 && tank.getFluid().amount==19);
  r.sim=19;r.actual=19;check(output.transfer(tank,r,80)==19 && tank.getFluid()==null);
 }
}
