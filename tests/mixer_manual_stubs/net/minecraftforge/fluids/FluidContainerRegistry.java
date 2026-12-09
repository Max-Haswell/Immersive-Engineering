package net.minecraftforge.fluids;
import net.minecraft.item.ItemStack;
public final class FluidContainerRegistry {
 public static class FluidContainerData {
  public final FluidStack fluid; public final ItemStack filledContainer,emptyContainer;
  public FluidContainerData(FluidStack f,ItemStack full,ItemStack empty){fluid=f;filledContainer=full;emptyContainer=empty;}
 }
 public static FluidContainerData[] data=new FluidContainerData[0];
 public static FluidContainerData[] getRegisteredFluidContainerData(){return data.clone();}
}
