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
    public boolean charge(IEnergyStorage source,final Context context)
    {
        if (active || source==null || context==null) return false;
        active=true;
        int before=0;
        boolean captured=false;
        try
        {
            before=source.getEnergyStored(); captured=true;
            if (!context.allowed()) return false;
            final int slot=context.selectedSlot(); final ItemStack held=context.held();
            if (slot<0 || slot>=9 || held==null || held.stackSize!=1) return false;
            final ItemStack snapshot=held.copy();
            if (!stillValid(context,slot,held,snapshot)) return false;
            MixerChargeItem.Result result=MixerChargeItem.charge(source,held,256,new MixerChargeItem.Check() {
                public boolean valid() { return stillValid(context,slot,held,snapshot); }
            });
            if (result==null || !stillValid(context,slot,held,snapshot)) return false;
            context.replace(slot,result.stack);
            return true;
        }
        catch (RuntimeException failure) { return false; }
        finally
        {
            // Keep the guard until notification completes: callbacks can re-enter here too.
            try { if (captured && source.getEnergyStored()!=before) context.changed(); }
            finally { active=false; }
        }
    }
    private static boolean stillValid(Context context,int slot,ItemStack held,ItemStack snapshot)
    {
        return context.allowed() && context.selectedSlot()==slot && context.held()==held
                && ItemStack.areItemStacksEqual(held,snapshot);
    }
}
