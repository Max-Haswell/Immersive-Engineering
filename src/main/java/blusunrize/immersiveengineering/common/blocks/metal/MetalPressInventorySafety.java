package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.item.ItemStack;

/** Bounds and strict stacking rules shared by the press inventory entry points. */
public final class MetalPressInventorySafety {
    private MetalPressInventorySafety() {}
    public static boolean slot(int index,int length) { return index>=0 && index<length; }
    public static boolean canMerge(ItemStack existing,ItemStack incoming) {
        if(incoming==null || incoming.getItem()==null || incoming.stackSize<=0)return false;
        return existing==null || existing.getItem()!=null && existing.stackSize>0
                && existing.getItem()==incoming.getItem() && existing.getItemDamage()==incoming.getItemDamage()
                && ItemStack.areItemStackTagsEqual(existing,incoming);
    }
    public static int stopped(int index,ItemStack[] inventory) {
        return inventory!=null && slot(index,inventory.length) && inventory[index]!=null ? index : -1;
    }
    public static void loadProgress(int[] target,int[] loaded,ItemStack[] inventory,boolean packet) {
        if(target==null || loaded==null || inventory==null)return;
        for(int i=0;i<target.length;i++) {
            if(i<loaded.length) {
                if(!packet || (target[i]<0) != (loaded[i]<0))target[i]=loaded[i];
            } else if(!packet) target[i]=i<inventory.length && inventory[i]!=null ? 0 : -1;
        }
    }
}
