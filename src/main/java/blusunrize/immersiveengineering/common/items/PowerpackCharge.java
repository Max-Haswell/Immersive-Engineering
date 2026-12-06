package blusunrize.immersiveengineering.common.items;

import cofh.api.energy.IEnergyContainerItem;
import net.minecraft.item.ItemStack;

/** Debit RF before installing a detached charged copy. The caller provides the re-entry guard. */
public final class PowerpackCharge
{
    public interface Context
    {
        boolean valid();
        int available();
        /** Revalidate and debit exactly amount; false must mean no debit. */
        boolean reserve(int amount);
        ItemStack current();
        void replace(ItemStack value);
    }
    private PowerpackCharge() {}
    public static int transfer(Context context,int maximum)
    {
        if (context==null || maximum<=0) return 0;
        try
        {
            if (!context.valid()) return 0;
            ItemStack original=context.current();
            if (original==null || original.stackSize!=1 || !(original.getItem() instanceof IEnergyContainerItem)) return 0;
            ItemStack snapshot=original.copy();
            int offer=Math.min(maximum,Math.max(0,context.available()));
            if (offer<=0) return 0;
            IEnergyContainerItem item=(IEnergyContainerItem)original.getItem();
            int accepted=item.receiveEnergy(snapshot.copy(),offer,true);
            if (accepted<=0 || accepted>offer || !context.valid() || context.current()!=original
                    || !ItemStack.areItemStacksEqual(original,snapshot) || !context.reserve(accepted)) return 0;
            ItemStack charged=snapshot.copy();
            int actual=item.receiveEnergy(charged,accepted,false);
            // Never refund after an untrusted callback: it may already have written elsewhere.
            if (actual<=0 || actual>accepted || charged.stackSize!=1 || charged.getItem()!=original.getItem() || !context.valid() || context.current()!=original
                    || !ItemStack.areItemStacksEqual(original,snapshot)) return 0;
            context.replace(charged);
            return actual;
        }
        catch (RuntimeException failure) { return 0; }
    }
}
