package blusunrize.immersiveengineering.common.items;

import net.minecraft.item.ItemStack;

/** Only advertise whole recipe batches which fit in the output slot. */
public final class BlueprintOutputAmount {
    private BlueprintOutputAmount() {}
    public static int preview(ItemStack output,int crafts) {
        if(output==null || output.getItem()==null || output.stackSize<=0 || crafts<=0)return 0;
        int limit=Math.min(64,output.getMaxStackSize());
        if(limit<=0 || output.stackSize>limit)return 0;
        int groups=Math.min(crafts,limit/output.stackSize);
        return groups*output.stackSize;
    }
}
