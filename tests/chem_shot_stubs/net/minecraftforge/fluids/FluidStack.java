package net.minecraftforge.fluids;
import net.minecraft.nbt.NBTTagCompound;
public class FluidStack {
 private final Fluid fluid; public int amount; public NBTTagCompound tag;
 public FluidStack(Fluid f,int n){fluid=f;amount=n;}
 public Fluid getFluid(){return fluid;}
 public FluidStack copy(){FluidStack c=new FluidStack(fluid,amount);c.tag=tag==null?null:tag.copy();return c;}
 public NBTTagCompound writeToNBT(NBTTagCompound n){n.setString("FluidName",fluid.getName());n.setInteger("Amount",amount);if(tag!=null)n.setTag("Tag",tag.copy());return n;}
 public static FluidStack loadFluidStackFromNBT(NBTTagCompound n){Fluid f=FluidRegistry.getFluid(n.getString("FluidName"));if(f==null)return null;FluidStack c=new FluidStack(f,n.getInteger("Amount"));if(n.hasKey("Tag",10))c.tag=n.getCompoundTag("Tag").copy();return c;}
}
