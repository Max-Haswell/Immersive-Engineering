package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Pure, bounded inventory plan for returning crafting containers to a mixer. */
public final class MixerRemainderPlan
{
    private MixerRemainderPlan() {}

    /**
     * Returns detached post-consumption slots, or null if the plan is invalid or a remainder
     * does not fit. The caller must resolve each consumed item's remainder separately and
     * distinguish a legitimate null from a failed container callback. No container callbacks run here. Item stack methods may invoke mod code.
     * The caller must revalidate the live inventory and machine before applying this snapshot.
     */
    public static ItemStack[] plan(ItemStack[] inventory, int[] consumed, ItemStack[][] remainders)
    {
        return planBounded(inventory,consumed,remainders,8);
    }

    /** Shared implementation for fixed-size machines; caller supplies a strict slot limit. */
    static ItemStack[] planBounded(ItemStack[] inventory, int[] consumed, ItemStack[][] remainders, int slotLimit)
    {
        if (slotLimit<0 || slotLimit>16 || inventory==null || consumed==null || remainders==null || inventory.length>slotLimit
                || consumed.length!=inventory.length || remainders.length!=inventory.length) return null;
        ItemStack[] result=new ItemStack[inventory.length];
        for (int i=0;i<inventory.length;i++)
        {
            ItemStack stack=inventory[i]; int count=consumed[i];
            if (count<0 || (stack==null && count!=0)) return null;
            if (stack!=null)
            {
                int limit=Math.min(64,stack.getMaxStackSize());
                if (stack.getItem()==null || limit<=0 || stack.stackSize<=0 || stack.stackSize>limit || count>stack.stackSize) return null;
                if (stack.stackSize>count) {
                    ItemStack remaining=stack.copy(); remaining.stackSize-=count;
                    if(remaining.stackSize>Math.min(64,remaining.getMaxStackSize())) return null;
                    result[i]=remaining;
                }
            }
            if (remainders[i]==null || remainders[i].length!=count) return null;
        }
        for (int i=0;i<remainders.length;i++) for (ItemStack remainder:remainders[i])
        {
            if (remainder==null) continue;
            if (remainder.getItem()==null || remainder.stackSize!=1 || remainder.getMaxStackSize()<=0) return null;
            boolean inserted=false;
            for (int slot=0;slot<result.length;slot++)
            {
                ItemStack existing=result[slot];
                if (existing!=null && existing.isItemEqual(remainder) && ItemStack.areItemStackTagsEqual(existing,remainder)
                        && existing.stackSize<Math.min(64,Math.min(existing.getMaxStackSize(),remainder.getMaxStackSize())))
                {
                    ItemStack merged=existing.copy();merged.stackSize++;
                    if(merged.stackSize>Math.min(64,merged.getMaxStackSize())) continue;
                    result[slot]=merged;inserted=true;break;
                }
            }
            if (!inserted) for (int slot=0;slot<result.length;slot++)
                if (result[slot]==null) { result[slot]=remainder.copy(); inserted=true; break; }
            if (!inserted) return null;
        }
        return result;
    }
}
