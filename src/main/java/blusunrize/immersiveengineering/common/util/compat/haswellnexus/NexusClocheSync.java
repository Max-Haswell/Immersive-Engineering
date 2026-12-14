package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;

/** Change only exact output variants. Crop seeds and soils remain untouched. */
public final class NexusClocheSync {
    private NexusClocheSync() {}
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null || IEContent.blockOres==null || IEContent.itemMetal==null)return 0;
        int count=0;
        for(int meta:new int[]{0,2}) {
            ItemStack[] sources={new ItemStack(IEContent.blockOres,1,meta),new ItemStack(IEContent.itemMetal,1,meta)};
            for(ItemStack source:sources) {
                ItemStack target=mapping.replacement(source);
                if(target!=null)count+=GardenClocheRecipe.replaceOutputsExact(source,target);
            }
        }
        return count;
    }
}
