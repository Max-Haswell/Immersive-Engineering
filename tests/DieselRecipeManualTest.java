import java.util.*;
import blusunrize.immersiveengineering.api.energy.DieselHandler;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.*;import net.minecraftforge.oredict.OreDictionary;
public class DieselRecipeManualTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Fluid p=new Fluid(),e=new Fluid();IEContent.fluidPlantoil=p;IEContent.fluidEthanol=e;
  List<ItemStack> l=new ArrayList<ItemStack>();OreDictionary.ores.put("empty",l);
  DieselHandler.addSqueezerRecipe("empty",80,new FluidStack(p,80),null);
  DieselHandler.addFermenterRecipe("empty",80,new FluidStack(e,80),null);
  check(DieselHandler.getPlantoilValuesSorted(false).isEmpty() && DieselHandler.getEthanolValuesSorted(false).isEmpty());
  l.add(null);l.add(new ItemStack(null));ItemStack a=new ItemStack("valid");l.add(a);
  check(DieselHandler.getPlantoilValuesSorted(false).get("valid")==80 && DieselHandler.getEthanolValuesSorted(false).get("valid")==80);
  DieselHandler.squeezerList.add(null);DieselHandler.fermenterList.add(null);
  check(DieselHandler.getPlantoilValuesSorted(true).size()==1 && DieselHandler.getEthanolValuesSorted(true).size()==1);
 }
}
