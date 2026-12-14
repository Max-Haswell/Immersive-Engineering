package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import net.minecraft.item.ItemStack;

/** Replaces IE's preferred stack only where it was one of the exact legacy IE stacks. */
public final class NexusPreferenceSync {
    private NexusPreferenceSync() {}
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(String key:new String[]{"oreCopper","oreLead","ingotCopper","ingotLead"}) {
            ItemStack prior=IEApi.getPreferredOreStack(key);
            ItemStack replacement=mapping.matchesKey(key,prior)?mapping.replacement(prior):null;
            if(replacement!=null) {
                IEApi.oreOutputPreference.put(key,replacement);
                changed++;
            }
        }
        if(changed>0)ExcavatorHandler.recalculateChances(true);
        return changed;
    }
}
