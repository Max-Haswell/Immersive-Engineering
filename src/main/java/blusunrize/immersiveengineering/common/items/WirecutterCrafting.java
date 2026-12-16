package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import net.minecraft.item.ItemStack;

/** Forge crafting remainder for the 1.7.10 metadata-based wirecutter. */
public final class WirecutterCrafting {
    private WirecutterCrafting() {}
    /** Vanilla-style wear fraction; invalid values are clamped for safe rendering. */
    public static double displayWear(ItemStack input,int configuredMax) {
        if(input==null || input.getItem()==null || input.getItemDamage()!=1)return 0;
        int max=Math.max(1,Math.min(1000000,configuredMax));
        int used=Math.max(0,Math.min(max,ItemNBTHelper.getInt(input,"cutterDmg")));
        return used/(double)max;
    }
    public static ItemStack remainder(ItemStack input,int configuredMax) {
        if(input==null || input.getItem()==null || input.getItemDamage()!=1 || input.stackSize!=1)return null;
        int max=Math.max(1,Math.min(1000000,configuredMax));
        int used=ItemNBTHelper.getInt(input,"cutterDmg");
        if(used<0 || used>=max-1)return null;
        ItemStack result=input.copy();
        ItemNBTHelper.setInt(result,"cutterDmg",used+1);
        return result;
    }
}
