package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Detect stable changes during callbacks; cannot detect temporary mutations that are undone. */
public final class GardenClocheInventorySnapshot
{
    private final ItemStack[] original, snapshot;
    private GardenClocheInventorySnapshot(ItemStack[] live)
    {
        original=live; snapshot=new ItemStack[live.length];
        for(int i=0;i<live.length;i++) snapshot[i]=live[i]==null ? null : live[i].copy();
    }
    public static GardenClocheInventorySnapshot capture(ItemStack[] live)
    {
        if(live==null || live.length!=7) return null;
        try
        {
            GardenClocheInventorySnapshot result=new GardenClocheInventorySnapshot(live);
            return result.unchanged(live) ? result : null;
        }
        catch(RuntimeException failed) { return null; }
    }
    public boolean unchanged(ItemStack[] live)
    {
        if(live!=original || live.length!=snapshot.length) return false;
        try
        {
            for(int i=0;i<snapshot.length;i++) if(!ItemStack.areItemStacksEqual(snapshot[i],live[i])) return false;
            return true;
        }
        catch(RuntimeException failed) { return false; }
    }
}
