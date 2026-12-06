package blusunrize.immersiveengineering.common.util.compat.minetweaker;
import minetweaker.api.item.IItemStack;
import net.minecraft.item.ItemStack;
public class MTHelper { public static ItemStack toStack(IItemStack stack){return stack.getStack();} public static net.minecraftforge.fluids.FluidStack toFluidStack(minetweaker.api.liquid.ILiquidStack stack){return stack.getFluid();} }
