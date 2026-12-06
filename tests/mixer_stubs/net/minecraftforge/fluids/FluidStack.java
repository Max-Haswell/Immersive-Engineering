package net.minecraftforge.fluids;
import net.minecraft.nbt.NBTTagCompound;
public class FluidStack {
    public int amount;
    private final String fluid, tag;
    public FluidStack(String fluid, int amount, String tag) { this.fluid = fluid; this.amount = amount; this.tag = tag; }
    public Object getFluid() { return fluid; }
    public String getLocalizedName() { return fluid; }
    public boolean containsFluid(FluidStack other) { return isFluidEqual(other) && amount >= other.amount; }
    public FluidStack copy() { return new FluidStack(fluid, amount, tag); }
    public boolean isFluidEqual(FluidStack other) { return other != null && fluid.equals(other.fluid) && tag.equals(other.tag); }
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) { nbt.setString("fluid", fluid); nbt.setString("tag", tag); nbt.setInteger("amount", amount); return nbt; }
    public static FluidStack loadFluidStackFromNBT(NBTTagCompound nbt) { String name = nbt.getString("fluid"); return name.isEmpty() ? null : new FluidStack(name, nbt.getInteger("amount"), nbt.getString("tag")); }
}
