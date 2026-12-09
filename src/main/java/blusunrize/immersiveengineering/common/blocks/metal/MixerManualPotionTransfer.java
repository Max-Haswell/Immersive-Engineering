package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Explicit single-container actions; never writes to adjacent inventories. */
public final class MixerManualPotionTransfer
{
    public interface Context {
        boolean allowed(); int selectedSlot(); ItemStack held();
        void replace(int slot,ItemStack stack); void changed();
    }
    private boolean active;
    public boolean isActive(){return active;}
    private static FluidStack fluid(ItemStack held,Fluid potion)
    {
        if (held==null || held.stackSize!=1 || held.getItem()!=Items.potionitem || held.hasTagCompound()) return null;
        int meta=held.getItemDamage();
        if (meta==0) return FluidRegistry.WATER==null ? null : new FluidStack(FluidRegistry.WATER,250);
        if (meta<0 || meta>=Short.MAX_VALUE || potion==null) return null;
        NBTTagCompound tag=new NBTTagCompound();tag.setInteger("IEPotionMeta",meta);
        FluidStack fluid=new FluidStack(potion,250,tag);
        // Only types that have an existing exact IE bottling recipe can be emptied.
        ItemStack empty=new ItemStack(Items.glass_bottle);
        for (BottlingMachineRecipe r:BottlingMachineRecipe.recipeList)
            if (r!=null && r.input instanceof ItemStack && r.fluidInput!=null && r.fluidInput.amount==250
                    && ((ItemStack)r.input).isItemEqual(empty) && ItemStack.areItemStacksEqual(r.output,held)
                    && r.fluidInput.isFluidEqual(fluid)) return fluid;
        return null;
    }
    public boolean transfer(MultiFluidTank tank,Fluid potion,Context context)
    {
        if (active || tank==null || context==null) return false;
        active=true;
        try
        {
            NBTTagCompound tankBefore=tank.writeToNBT(new NBTTagCompound());
            if (!context.allowed()) return false;
            int slot=context.selectedSlot(); ItemStack held=context.held();
            if (slot<0 || slot>=9 || held==null) return false;
            ItemStack snapshot=held.copy(); FluidStack fluid=fluid(snapshot,potion);
            MixerRegisteredFluidContainer.Transfer registered=null;
            MixerDynamicFluidContainer.Transfer dynamic=null;
            if(fluid==null)
            {
                registered=MixerRegisteredFluidContainer.fromFilled(snapshot);
                if(registered!=null) fluid=registered.fluid.copy();
                else
                {
                    dynamic=MixerDynamicFluidContainer.drain(snapshot,Math.min(8000,tank.getCapacity()-tank.getFluidAmount()));
                    if(dynamic==null) return false;
                    fluid=dynamic.fluid.copy();
                }
            }
            ItemStack empty=dynamic!=null ? dynamic.result.copy() : registered!=null ? registered.empty.copy() : new ItemStack(Items.glass_bottle);
            ItemStack emptySnapshot=empty.copy();
            if (tank.fill(fluid,false)!=fluid.amount || !valid(context,slot,held,snapshot)
                    || !tankBefore.equals(tank.writeToNBT(new NBTTagCompound()))
                    || (registered!=null && !MixerRegisteredFluidContainer.same(registered,MixerRegisteredFluidContainer.fromFilled(snapshot)))) return false;
            // Reserve the container first: a failing/malicious callback can lose it, never duplicate it.
            context.replace(slot,empty);
            if (!valid(context,slot,empty,emptySnapshot) || !tankBefore.equals(tank.writeToNBT(new NBTTagCompound()))
                    || (registered!=null && !MixerRegisteredFluidContainer.same(registered,MixerRegisteredFluidContainer.fromFilled(snapshot)))
                    || tank.fill(fluid,false)!=fluid.amount) return false;
            if (tank.fill(fluid,true)!=fluid.amount) return false;
            try { context.changed(); } catch (RuntimeException ignored) { /* transfer already completed */ }
            return true;
        }
        catch (RuntimeException failure) { return false; }
        finally { active=false; }
    }
    /** Fill one held compatible container from the top fluid layer. */
    public boolean fillBottle(MultiFluidTank tank,Fluid potion,Context context)
    {
        if (active || tank==null || context==null) return false;
        active=true; boolean reserved=false;
        try
        {
            NBTTagCompound before=tank.writeToNBT(new NBTTagCompound());
            if (!context.allowed()) return false;
            int slot=context.selectedSlot(); ItemStack held=context.held();
            if (slot<0 || slot>=9 || held==null || held.stackSize!=1) return false;
            ItemStack snapshot=held.copy(); FluidStack top=tank.getFluid();
            if (top==null) return false;
            boolean bottle=!held.hasTagCompound() && held.isItemEqual(new ItemStack(Items.glass_bottle));
            ItemStack output=null;
            if (bottle && top.amount>=250 && top.getFluid()==FluidRegistry.WATER && top.tag==null) output=new ItemStack(Items.potionitem,1,0);
            else if (bottle && top.amount>=250 && top.getFluid()==potion && potion!=null)
            {
                for (BottlingMachineRecipe r:BottlingMachineRecipe.recipeList)
                    if (r!=null && r.input instanceof ItemStack && ((ItemStack)r.input).isItemEqual(snapshot)
                            && ItemStack.areItemStackTagsEqual((ItemStack)r.input,snapshot)
                            && r.fluidInput!=null && r.fluidInput.amount==250 && r.fluidInput.isFluidEqual(top)
                            && r.output!=null && r.output.getItem()==Items.potionitem && r.output.stackSize==1
                            && !r.output.hasTagCompound() && top.tag!=null && top.tag.hasKey("IEPotionMeta",3)
                            && r.output.getItemDamage()==top.tag.getInteger("IEPotionMeta"))
                    { output=r.output.copy(); break; }
            }
            MixerRegisteredFluidContainer.Transfer registered=null;
            MixerDynamicFluidContainer.Transfer dynamic=null;
            if(output==null)
            {
                registered=MixerRegisteredFluidContainer.fromEmpty(snapshot,top);
                if(registered!=null) output=registered.filled.copy();
                else
                {
                    dynamic=MixerDynamicFluidContainer.fill(snapshot,top,8000);
                    if(dynamic==null) return false;
                    output=dynamic.result.copy();
                }
            }
            if (!valid(context,slot,held,snapshot) || !before.equals(tank.writeToNBT(new NBTTagCompound()))
                    || (registered!=null && !MixerRegisteredFluidContainer.same(registered,MixerRegisteredFluidContainer.fromEmpty(snapshot,top)))) return false;
            FluidStack request=top.copy(); request.amount=dynamic!=null ? dynamic.fluid.amount : registered!=null ? registered.fluid.amount : 250;
            FluidStack available=tank.drain(request,false);
            if (available==null || available.amount!=request.amount || !available.isFluidEqual(request)) return false;
            // Reserve liquid before invoking inventory callbacks, preventing duplicate output.
            FluidStack taken=tank.drain(request,true);
            if (taken==null || taken.amount!=request.amount || !taken.isFluidEqual(request)) return false;
            reserved=true;
            NBTTagCompound after=tank.writeToNBT(new NBTTagCompound());
            if (!valid(context,slot,held,snapshot) || !after.equals(tank.writeToNBT(new NBTTagCompound()))
                    || (registered!=null && !MixerRegisteredFluidContainer.same(registered,MixerRegisteredFluidContainer.fromEmpty(snapshot,top)))) return false;
            context.replace(slot,output);
            return true;
        }
        catch (RuntimeException failure) { return false; }
        finally
        {
            try { if (reserved) context.changed(); }
            catch (RuntimeException ignored) { /* liquid was already reserved */ }
            finally { active=false; }
        }
    }
    private static boolean valid(Context context,int slot,ItemStack identity,ItemStack snapshot)
    {
        return context.allowed() && context.selectedSlot()==slot && context.held()==identity
                && ItemStack.areItemStacksEqual(identity,snapshot);
    }
}
