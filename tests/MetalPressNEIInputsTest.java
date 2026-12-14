import java.util.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import blusunrize.immersiveengineering.client.nei.MetalPressNEIInputs;
public class MetalPressNEIInputsTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[]args){
  ItemStack a=new ItemStack(new Object()),b=new ItemStack(new Object());b.stackSize=3;
  OreDictionary.ores.put("ingotExample",new ArrayList<ItemStack>(Arrays.asList(a,b,null)));
  List<ItemStack> copies=MetalPressNEIInputs.copy("ingotExample",4);
  check(copies.size()==2 && copies.get(0)!=a && copies.get(1)!=b && copies.get(0).stackSize==4 && copies.get(1).stackSize==4 && a.stackSize==1 && b.stackSize==3);
  copies.get(0).stackSize=7;check(a.stackSize==1);
  check(MetalPressNEIInputs.copy(a,2).get(0).stackSize==2 && a.stackSize==1);
  check(MetalPressNEIInputs.copy("missing",1).isEmpty() && MetalPressNEIInputs.copy(a,0).isEmpty() && MetalPressNEIInputs.copy(null,1).isEmpty());
 }
}
