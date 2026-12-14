package net.minecraftforge.fluids;
import net.minecraft.item.ItemStack;
public class FluidContainerRegistry {
 public static ItemStack bucket; public static FluidStack content;
 public static FluidStack getFluidForFilledItem(ItemStack stack){return stack!=null && bucket!=null && stack.getItem()==bucket.getItem()?content:null;}
}
