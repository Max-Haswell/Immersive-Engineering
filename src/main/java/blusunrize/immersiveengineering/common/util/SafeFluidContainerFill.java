package blusunrize.immersiveengineering.common.util;

import blusunrize.immersiveengineering.common.blocks.metal.MixerDynamicFluidContainer;
import blusunrize.immersiveengineering.common.blocks.metal.MixerRegisteredFluidContainer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/** Produce one filled item on a detached copy and debit exactly the verified amount. */
public final class SafeFluidContainerFill {
    private SafeFluidContainerFill() {}
    private static boolean sameTank(FluidTank tank,FluidStack original) {
        FluidStack current=tank.getFluid();
        return current!=null && original.amount==current.amount && original.isFluidEqual(current);
    }
    private static boolean fits(ItemStack output,ItemStack result) {
        if(result==null || result.stackSize!=1 || result.getMaxStackSize()<1)return false;
        if(output==null)return true;
        if(!output.isItemEqual(result) || !ItemStack.areItemStackTagsEqual(output,result) || output.stackSize<=0
                || output.stackSize>=Math.min(64,Math.min(output.getMaxStackSize(),result.getMaxStackSize())))return false;
        ItemStack merged=output.copy();merged.stackSize++;
        return merged.stackSize<=Math.min(64,merged.getMaxStackSize());
    }
    /** One input is consumed by the caller; both the initial and remaining stacks must be valid. */
    private static boolean validInput(ItemStack stack) {
        if(stack==null || stack.getItem()==null || stack.stackSize<=0 || stack.stackSize>Math.min(64,stack.getMaxStackSize()))return false;
        if(stack.stackSize==1)return true;
        ItemStack remainder=stack.copy();remainder.stackSize--;
        return remainder.stackSize<=Math.min(64,remainder.getMaxStackSize());
    }
    /** Empty one registered or dynamic container only if its resulting item fits. */
    public static ItemStack drain(FluidTank tank,ItemStack input,ItemStack output) {
        if(tank==null || input==null || input.getItem()==null || input.stackSize<=0)return null;
        try {
            if(!validInput(input))return null;
            FluidStack existing=tank.getFluid()==null?null:tank.getFluid().copy();
            ItemStack before=input.copy(), outBefore=output==null?null:output.copy(),single=input.copy();single.stackSize=1;
            MixerRegisteredFluidContainer.Transfer registered=MixerRegisteredFluidContainer.fromFilled(single);
            ItemStack result;FluidStack used;
            if(registered!=null){result=registered.empty.copy();used=registered.fluid.copy();}
            else {
                long room=(long)tank.getCapacity()-tank.getFluidAmount();
                if(room<=0)return null;
                MixerDynamicFluidContainer.Transfer dynamic=MixerDynamicFluidContainer.drain(single,(int)Math.min(8000L,room));
                if(dynamic==null)return null;
                result=dynamic.result.copy();used=dynamic.fluid.copy();
            }
            FluidStack current=tank.getFluid();
            if(result.stackSize!=1 || result.getItem()==null || used.getFluid()==null || used.amount<=0
                    || (existing==null?current!=null:current==null || current.amount!=existing.amount || !current.isFluidEqual(existing))
                    || !ItemStack.areItemStacksEqual(before,input) || !ItemStack.areItemStacksEqual(outBefore,output)
                    || !fits(outBefore,result) || !validInput(input) || tank.fill(used,false)!=used.amount)return null;
            current=tank.getFluid();
            if((existing==null?current!=null:current==null || current.amount!=existing.amount || !current.isFluidEqual(existing))
                    || !ItemStack.areItemStacksEqual(before,input) || !ItemStack.areItemStacksEqual(outBefore,output) || !validInput(input))return null;
            current=tank.getFluid();
            if((existing==null?current!=null:current==null || current.amount!=existing.amount || !current.isFluidEqual(existing))
                    || !ItemStack.areItemStacksEqual(before,input) || !ItemStack.areItemStacksEqual(outBefore,output))return null;
            if(tank.fill(used,true)!=used.amount)return null;
            return result;
        } catch(RuntimeException failure) { return null; }
    }
    public static ItemStack fill(FluidTank tank,ItemStack input,ItemStack output) {
        if(tank==null || input==null || input.getItem()==null || input.stackSize<=0 || tank.getFluid()==null || tank.getFluidAmount()<=0)return null;
        try {
            if(!validInput(input))return null;
            FluidStack initial=tank.getFluid().copy();ItemStack before=input.copy();ItemStack outBefore=output==null?null:output.copy();
            ItemStack single=input.copy();single.stackSize=1;
            MixerRegisteredFluidContainer.Transfer registered=MixerRegisteredFluidContainer.fromEmpty(single,initial);
            ItemStack result;FluidStack used;
            if(registered!=null){result=registered.filled.copy();used=registered.fluid.copy();}
            else {
                MixerDynamicFluidContainer.Transfer dynamic=MixerDynamicFluidContainer.fill(single,initial,8000);
                if(dynamic==null)return null;
                result=dynamic.result.copy();used=dynamic.fluid.copy();
            }
            if(result.stackSize!=1 || result.getItem()==null || used.amount<=0 || used.amount>initial.amount || !initial.isFluidEqual(used)
                    || !sameTank(tank,initial) || !ItemStack.areItemStacksEqual(before,input)
                    || !ItemStack.areItemStacksEqual(outBefore,output))return null;
            if(!fits(outBefore,result) || !validInput(input) || !sameTank(tank,initial) || !ItemStack.areItemStacksEqual(before,input)
                    || !ItemStack.areItemStacksEqual(outBefore,output))return null;
            FluidStack drained=tank.drain(used.amount,true);
            if(drained==null || drained.amount!=used.amount || !drained.isFluidEqual(used))return null;
            return result;
        } catch(RuntimeException failure) { return null; }
    }
}
