package blusunrize.immersiveengineering.api.crafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
public class BottlingMachineRecipe {
 public static ItemStack output,input; public static FluidStack fluid;
 public static void addRecipe(ItemStack o,Object i,FluidStack f){output=o;input=(ItemStack)i;fluid=f;}
}
