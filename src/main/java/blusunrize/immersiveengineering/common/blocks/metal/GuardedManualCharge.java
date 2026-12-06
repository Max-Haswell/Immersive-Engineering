package blusunrize.immersiveengineering.common.blocks.metal;

import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;

/** Prevent re-entry and stale-slot writes while invoking an untrusted RF item. */
public final class GuardedManualCharge
{
    public interface Context
    {
        boolean allowed();
        int selectedSlot();
        ItemStack held();
        void replace(int slot,ItemStack stack);
        void changed();
    }
    private boolean active;
    public boolean isActive() { return active; }
    public boolean charge(IEnergyStorage source,Context context)
    {
        if (active || source==null || context==null) return false;
        active=true;
        int before=0;
        boolean captured=false;
        try
        {
            before=source.getEnergyStored(); captured=true;
            if (!context.allowed()) return false;
            int slot=context.selectedSlot(); ItemStack held=context.held();
            if (slot<0 || slot>=9 || held==null || held.stackSize!=1) return false;
            ItemStack snapshot=held.copy();
            if (!stillValid(context,slot,held,snapshot)) return false;
            MixerChargeItem.Result result=MixerChargeItem.charge(source,held,256);
            if (result==null || !stillValid(context,slot,held,snapshot)) return false;
            context.replace(slot,result.stack);
            return true;
        }
        catch (RuntimeException failure) { return false; }
        finally
        {
            active=false;
            // Even if an untrusted item throws or a permission changes after debit, persist the loss.
            if (captured && source.getEnergyStored()!=before) context.changed();
        }
    }
    private static boolean stillValid(Context context,int slot,ItemStack held,ItemStack snapshot)
    {
        return context.allowed() && context.selectedSlot()==slot && context.held()==held
                && ItemStack.areItemStacksEqual(held,snapshot);
    }
}
