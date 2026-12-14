package blusunrize.immersiveengineering.api.energy;import java.util.*;import net.minecraft.item.ItemStack;import net.minecraftforge.fluids.FluidStack;public class DieselHandler {
 public static class SqueezerRecipe{public ItemStack output;public Object input;public int time;public FluidStack fluid;public SqueezerRecipe(Object in,int t,FluidStack f,ItemStack o){input=in;time=t;fluid=f;output=o;}}
 public static class FermenterRecipe{public ItemStack output;public Object input;public int time;public FluidStack fluid;public FermenterRecipe(Object in,int t,FluidStack f,ItemStack o){input=in;time=t;fluid=f;output=o;}}
 public static List<SqueezerRecipe> squeezerList=new ArrayList<SqueezerRecipe>();public static List<FermenterRecipe> fermenterList=new ArrayList<FermenterRecipe>();}
