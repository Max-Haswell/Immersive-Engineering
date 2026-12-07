package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Prepares detached crafting remainders; not yet wired into the mixer process. */
public final class MixerRemainderResolver
{
    private MixerRemainderResolver() {}

    /**
     * Resolves one container per consumed item, using fresh single-item copies for each
     * Forge callback. A missing or malformed declared container or a runtime exception
     * fails closed. Broken damageable containers are discarded like crafting leftovers.
     * This does not make callbacks transactional: the caller must revalidate all live
     * machine state after calling this method and after any other external callback.
     */
    public static ItemStack[][] resolve(ItemStack[] inventory, int[] consumed)
    {
        if (inventory==null || consumed==null || inventory.length>8 || inventory.length!=consumed.length) return null;
        try
        {
            // Snapshot all inputs before any item callback; never pass live stacks to a mod.
            int[] counts=consumed.clone();
            ItemStack[] snapshot=new ItemStack[inventory.length];
            for (int i=0;i<inventory.length;i++)
            {
                ItemStack stack=inventory[i]; int count=counts[i];
                if (count<0 || count>64 || (stack==null && count!=0)) return null;
                if (stack!=null)
                {
                    if (stack.getItem()==null || stack.stackSize<=0 || count>stack.stackSize) return null;
                    snapshot[i]=stack.copy();
                }
            }
            ItemStack[][] result=new ItemStack[inventory.length][];
            for (int i=0;i<snapshot.length;i++)
            {
                result[i]=new ItemStack[counts[i]];
                for (int j=0;j<counts[i];j++)
                {
                    ItemStack probe=snapshot[i].copy(); probe.stackSize=1;
                    if (!probe.getItem().hasContainerItem(probe)) continue;
                    ItemStack input=snapshot[i].copy(); input.stackSize=1;
                    ItemStack remainder=input.getItem().getContainerItem(input);
                    if (remainder==null || remainder.getItem()==null || remainder.stackSize!=1) return null;
                    remainder=remainder.copy();
                    if (remainder.isItemStackDamageable() && remainder.getItemDamage()>remainder.getMaxDamage()) continue;
                    if (remainder.getMaxStackSize()<=0) return null;
                    result[i][j]=remainder;
                }
            }
            return result;
        }
        catch (RuntimeException failedCallback) { return null; }
    }
}
