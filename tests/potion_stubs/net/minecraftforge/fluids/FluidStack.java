package net.minecraftforge.fluids;
import net.minecraft.nbt.NBTTagCompound;
public class FluidStack {
 public final Fluid fluid; public int amount; public NBTTagCompound tag;
 public FluidStack(Fluid f,int n){this(f,n,null);} public FluidStack(Fluid f,int n,NBTTagCompound t){fluid=f;amount=n;tag=t==null?null:t.copy();}
 public String getLocalizedName(){return fluid.name;}
 public Fluid getFluid(){return fluid;}
 public boolean isFluidEqual(FluidStack s){return s!=null && fluid==s.fluid && (tag==null?s.tag==null:tag.equals(s.tag));}
 public boolean containsFluid(FluidStack s){return isFluidEqual(s) && amount>=s.amount;}
 public FluidStack copy(){return new FluidStack(fluid,amount,tag);}
 public NBTTagCompound writeToNBT(NBTTagCompound n){n.setInteger("amount",amount);n.setString("fluid",fluid.name);if(tag!=null)n.setTag("tag",tag);return n;}
 public static FluidStack loadFluidStackFromNBT(NBTTagCompound n){return null;}
}
