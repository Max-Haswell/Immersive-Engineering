package blusunrize.immersiveengineering.api.crafting;
import java.util.*;import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.FluidStack;
public class BottlingMachineRecipe {
 public static final List<BottlingMachineRecipe> recipes=new ArrayList<BottlingMachineRecipe>();
 public ItemStack input,output;public FluidStack fluid;
 public static void addRecipe(ItemStack o,Object i,FluidStack f){BottlingMachineRecipe r=new BottlingMachineRecipe();r.input=(ItemStack)i;r.output=o;r.fluid=f;recipes.add(r);}
 public static BottlingMachineRecipe findRecipe(ItemStack i,FluidStack f){for(BottlingMachineRecipe r:recipes)if(r.input.item==i.item && r.input.damage==i.damage && r.fluid.fluid==f.fluid && r.fluid.amount<=f.amount)return r;return null;}
}
