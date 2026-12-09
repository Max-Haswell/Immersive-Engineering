package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

/** Prepare a bounded transfer on detached copies; never passes a live player stack to callbacks. */
public final class MixerDynamicFluidContainer
{
    private MixerDynamicFluidContainer() {}
    public static final class Transfer
    {
        public final ItemStack result;
        public final FluidStack fluid;
        private Transfer(ItemStack result,FluidStack fluid) { this.result=result; this.fluid=fluid; }
    }
    private static boolean eligible(ItemStack stack)
    { return stack!=null && stack.stackSize==1 && stack.getItem() instanceof IFluidContainerItem; }
    private static FluidStack read(IFluidContainerItem item,ItemStack stack)
    {
        FluidStack value=item.getFluid(stack.copy());
        return value==null ? null : value.copy();
    }
    private static boolean validStack(ItemStack before,ItemStack after)
    { return after!=null && after.stackSize==1 && after.getItem()==before.getItem(); }
    public static Transfer drain(ItemStack stack,int maximum)
    {
        if(!eligible(stack) || maximum<=0 || maximum>8000) return null;
        try
        {
            IFluidContainerItem item=(IFluidContainerItem)stack.getItem();
            FluidStack before=read(item,stack);
            if(before==null || before.getFluid()==null || before.amount<=0) return null;
            ItemStack simulate=stack.copy(), result=stack.copy();
            FluidStack predicted=item.drain(simulate,maximum,false);
            if(predicted!=null) predicted=predicted.copy();
            if(predicted==null || predicted.amount<=0 || predicted.amount>maximum || predicted.amount>before.amount
                    || !predicted.isFluidEqual(before) || !validStack(stack,simulate)) return null;
            FluidStack taken=item.drain(result,predicted.amount,true);
            if(taken!=null) taken=taken.copy();
            if(taken==null || taken.amount!=predicted.amount || !taken.isFluidEqual(predicted) || !validStack(stack,result)) return null;
            FluidStack after=read(item,result); int remaining=before.amount-taken.amount;
            if(remaining==0 ? after!=null && after.amount!=0
                    : after==null || after.amount!=remaining || !after.isFluidEqual(before)) return null;
            return new Transfer(result.copy(),taken.copy());
        }
        catch(RuntimeException failure) { return null; }
    }
    public static Transfer fill(ItemStack stack,FluidStack source,int maximum)
    {
        if(!eligible(stack) || source==null || source.getFluid()==null || source.amount<=0 || maximum<=0 || maximum>8000) return null;
        try
        {
            IFluidContainerItem item=(IFluidContainerItem)stack.getItem();
            FluidStack before=read(item,stack);
            if(before!=null && (before.amount<=0 || !before.isFluidEqual(source))) return null;
            FluidStack offer=source.copy(); offer.amount=Math.min(source.amount,maximum);
            ItemStack simulate=stack.copy(), result=stack.copy();
            int predicted=item.fill(simulate,offer.copy(),false);
            if(predicted<=0 || predicted>offer.amount || !validStack(stack,simulate)) return null;
            FluidStack actualOffer=offer.copy(); actualOffer.amount=predicted;
            int accepted=item.fill(result,actualOffer,true);
            if(accepted!=predicted || !validStack(stack,result)) return null;
            FluidStack after=read(item,result);
            long target=(before==null?0L:before.amount)+(long)accepted;
            if(after==null || after.amount!=target || !after.isFluidEqual(source)) return null;
            FluidStack taken=source.copy(); taken.amount=accepted;
            return new Transfer(result.copy(),taken);
        }
        catch(RuntimeException failure) { return null; }
    }
}
