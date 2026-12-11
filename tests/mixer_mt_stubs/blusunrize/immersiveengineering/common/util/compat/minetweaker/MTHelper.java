package blusunrize.immersiveengineering.common.util.compat.minetweaker;
import minetweaker.api.item.*;
import minetweaker.api.oredict.*;
import minetweaker.api.liquid.*;
import net.minecraftforge.fluids.FluidStack;
public class MTHelper {
 public static net.minecraft.item.ItemStack toStack(IItemStack i){return i==null?null:i.getStack();}
 public static Object toObject(IIngredient i){return i instanceof IItemStack ? ((IItemStack)i).getStack() : i instanceof IOreDictEntry ? ((IOreDictEntry)i).getName() : null;}
 public static FluidStack toFluidStack(ILiquidStack f){return f.getFluid();}
}
