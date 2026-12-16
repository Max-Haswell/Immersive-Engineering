package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/** Bounded transfer from a single-fluid tank; caller checks target identity and access. */
public final class ProcessingFluidOutput {
    public interface Receiver {
        boolean valid();
        int fill(FluidStack fluid, boolean execute);
    }
    private boolean active;
    private static boolean same(FluidStack a,FluidStack b) {
        return a==null ? b==null : b!=null && a.amount==b.amount && a.isFluidEqual(b);
    }
    /** Returns the net amount debited, including uncertain transfers; never refunds uncertainty. */
    public int transfer(FluidTank tank,Receiver receiver,int limit) {
        if(active || tank==null || receiver==null || limit<=0)return 0;
        active=true;
        int debit=0;
        try {
            FluidStack original=tank.getFluid();
            if(original==null || original.getFluid()==null || original.amount<=0)return 0;
            original=original.copy();
            int offered=Math.min(limit,original.amount);
            FluidStack request=original.copy();request.amount=offered;
            if(!receiver.valid() || !same(original,tank.getFluid()))return 0;
            int simulated=receiver.fill(request.copy(),false);
            if(simulated<=0 || simulated>offered || !same(original,tank.getFluid()))return 0;
            if(!receiver.valid() || !same(original,tank.getFluid()))return 0;
            FluidStack removed=tank.drain(simulated,true);
            if(removed==null || removed.amount<=0)return 0;
            debit=removed.amount;
            if(removed.amount!=simulated || !removed.isFluidEqual(original))return debit;
            FluidStack after=tank.getFluid()==null?null:tank.getFluid().copy();
            int accepted=receiver.fill(removed.copy(),true);
            if(accepted<0 || accepted>removed.amount || !same(after,tank.getFluid()))return debit;
            if(accepted<removed.amount) {
                FluidStack remainder=removed.copy();remainder.amount-=accepted;
                int restored=tank.fill(remainder,true);
                if(restored>0 && restored<=remainder.amount)debit-=restored;
            }
            return debit;
        } catch(RuntimeException uncertain) { return debit; }
        finally { active=false; }
    }
}
