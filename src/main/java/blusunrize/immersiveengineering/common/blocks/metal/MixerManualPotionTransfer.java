package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Explicit one-bottle action. No adjacent inventory or global fluid-container registration. */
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
            if (fluid==null || tank.fill(fluid,false)!=250 || !valid(context,slot,held,snapshot)
                    || !tankBefore.equals(tank.writeToNBT(new NBTTagCompound()))) return false;
            ItemStack empty=new ItemStack(Items.glass_bottle), emptySnapshot=empty.copy();
            // Reserve the bottle first: a failing/malicious callback can lose it, never duplicate it.
            context.replace(slot,empty);
            if (!valid(context,slot,empty,emptySnapshot) || !tankBefore.equals(tank.writeToNBT(new NBTTagCompound()))
                    || tank.fill(fluid,false)!=250) return false;
            if (tank.fill(fluid,true)!=250) return false;
            try { context.changed(); } catch (RuntimeException ignored) { /* transfer already completed */ }
            return true;
        }
        catch (RuntimeException failure) { return false; }
        finally { active=false; }
    }
    private static boolean valid(Context context,int slot,ItemStack identity,ItemStack snapshot)
    {
        return context.allowed() && context.selectedSlot()==slot && context.held()==identity
                && ItemStack.areItemStacksEqual(identity,snapshot);
    }
}
