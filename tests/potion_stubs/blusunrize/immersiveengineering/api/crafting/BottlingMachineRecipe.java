package blusunrize.immersiveengineering.api.crafting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
public class BottlingMachineRecipe {
 public final ItemStack output,input; public final FluidStack fluid,fluidInput;
 public BottlingMachineRecipe(ItemStack o,ItemStack i,FluidStack f){output=o;input=i;fluid=f;fluidInput=f;}
 public static final List<BottlingMachineRecipe> recipes=new ArrayList<BottlingMachineRecipe>();
 public static final List<BottlingMachineRecipe> recipeList=recipes;
 public static void addRecipe(ItemStack o,Object i,FluidStack f){recipes.add(new BottlingMachineRecipe(o,(ItemStack)i,f));}
}
