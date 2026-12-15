package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Add exact Nexus alternatives to bounded local lists, never to live Ore Dictionary lists. */
final class NexusInputAlternatives {
    private NexusInputAlternatives() {}
    static Object extend(NexusStackMapping mapping,Object value) {
        if(mapping==null || value==null || value.getClass()!=ArrayList.class)return value;
        for(String name:OreDictionary.getOreNames()) if(OreDictionary.getOres(name)==value)return value;
        ArrayList<?> original=(ArrayList<?>)value;
        if(original.isEmpty() || original.size()>256)return value;
        ArrayList<ItemStack> result=new ArrayList<ItemStack>(original.size());
        for(Object entry:original) {
            if(!(entry instanceof ItemStack))return value;
            ItemStack stack=(ItemStack)entry;
            if(stack.getItem()==null || stack.stackSize<=0)return value;
            result.add(stack);
        }
        boolean changed=false;
        for(Object entry:original) {
            ItemStack stack=(ItemStack)entry;
            if(!mapping.isSource(stack))continue;
            ItemStack target=mapping.replacement(stack);
            if(target==null)continue;
            boolean found=false;
            for(ItemStack other:result)
                if(other.getItem()==target.getItem() && other.getItemDamage()==target.getItemDamage() && !other.hasTagCompound()) {found=true;break;}
            if(!found){result.add(target);changed=true;}
        }
        return changed?result:value;
    }
}
