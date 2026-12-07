import java.util.Arrays;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchCompletionGuard;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class AutoWorkbenchCompletionGuardTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static class Energy implements IEnergyStorage {
  int value=512; boolean throwing; Runnable onRead;
  public int getEnergyStored(){if(throwing)throw new IllegalStateException();if(onRead!=null)onRead.run();return value;}
  public int getMaxEnergyStored(){return 32000;} public int receiveEnergy(int n,boolean sim){return 0;}
  public int extractEnergy(int n,boolean sim){if(!sim)value-=n;return n;}
 }
 public static void main(String[] args){
  Item blueprint=new Item(),ingredient=new Item(),out=new Item();
  ItemStack[] live=new ItemStack[18];live[0]=new ItemStack(blueprint);live[1]=new ItemStack(ingredient,2);live[17]=new ItemStack(out,3);
  live[1].stackTagCompound=new NBTTagCompound();live[1].stackTagCompound.setString("name","a");
  ItemStack[] inputs=Arrays.copyOfRange(live,1,17), output={live[17]};ItemStack product=new ItemStack(out);Energy energy=new Energy();
  AutoWorkbenchCompletionGuard g=AutoWorkbenchCompletionGuard.capture(live,inputs,output,product,energy,0);
  check(g!=null && g.getStoredEnergy()==512 && g.unchanged(live,inputs,output,product,energy,0));
  live[1].stackTagCompound.setString("name","b");check(!g.unchanged(live,inputs,output,product,energy,0));live[1].stackTagCompound.setString("name","a");
  ItemStack saved=live[0];live[0]=new ItemStack(ingredient);check(!g.unchanged(live,inputs,output,product,energy,0));live[0]=saved;
  saved=live[2];live[2]=new ItemStack(ingredient);check(!g.unchanged(live,inputs,output,product,energy,0));live[2]=saved;
  saved=inputs[1];inputs[1]=new ItemStack(ingredient);check(!g.unchanged(live,inputs,output,product,energy,0));inputs[1]=saved;
  saved=output[0];output[0]=null;check(!g.unchanged(live,inputs,output,product,energy,0));output[0]=saved;
  saved=live[17];live[17]=null;check(!g.unchanged(live,inputs,output,product,energy,0));live[17]=saved;
  product.stackSize=2;check(!g.unchanged(live,inputs,output,product,energy,0));product.stackSize=1;
  check(!g.unchanged(live,inputs,output,product,energy,1));
  check(!g.unchanged(live,inputs.clone(),output,product,energy,0));
  energy.value=384;check(!g.unchanged(live,inputs,output,product,energy,0));
  check(g.unchangedWithEnergy(live,inputs,output,product,energy,0,384));energy.value=512;
  energy.throwing=true;check(!g.unchanged(live,inputs,output,product,energy,0));check(AutoWorkbenchCompletionGuard.capture(live,inputs,output,product,energy,0)==null);energy.throwing=false;
  energy.onRead=new Runnable(){public void run(){live[1].stackSize=1;}};
  check(!g.unchanged(live,inputs,output,product,energy,0));energy.onRead=null;live[1].stackSize=2;
  inputs[1]=new ItemStack(ingredient);check(AutoWorkbenchCompletionGuard.capture(live,inputs,output,product,energy,0)==null);
  check(AutoWorkbenchCompletionGuard.capture(new ItemStack[17],inputs,output,product,energy,0)==null);
 }
}
