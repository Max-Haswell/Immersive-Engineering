package net.minecraftforge.fluids;
import net.minecraft.item.ItemStack;
import java.util.IdentityHashMap;
public final class FluidContainerRegistry {
 public static final IdentityHashMap<Object,FluidStack> containers=new IdentityHashMap<Object,FluidStack>();
 public static FluidStack getFluidForFilledItem(ItemStack stack){FluidStack f=containers.get(stack.getItem());return f==null ? null : f.copy();}
}
