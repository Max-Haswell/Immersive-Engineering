package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.ComparableItemStack;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Optional TConstruct rod names; absent ore names must not crash initialization. */
public final class TConstructProjectiles {
    private TConstructProjectiles() {}
    private static boolean add(String ore,double damage,int[][] colours) {
        if(!OreDictionary.doesOreNameExist(ore))return false;
        List<ItemStack> entries=OreDictionary.getOres(ore);
        if(entries==null || entries.isEmpty())return false;
        for(ItemStack stack:entries)
            if(stack==null || stack.getItem()==null || stack.stackSize<=0 || RailgunHandler.getProjectileProperties(stack)!=null)return false;
        ItemStack preferred=IEApi.getPreferredOreStack(ore);
        if(preferred==null || preferred.getItem()==null || preferred.stackSize<=0)return false;
        ComparableItemStack key=new ComparableItemStack(ore);
        if(RailgunHandler.projectilePropertyMap.containsKey(key))return false;
        RailgunHandler.registerProjectileProperties(key,damage,1.25).setColourMap(colours);
        return true;
    }
    public static int register() {
        int count=0;
        int[][] iron={{0xd8d8d8,0xd8d8d8,0xd8d8d8,0xa8a8a8,0x686868,0x686868}};
        int[][] steel={{0xb4b4b4,0xb4b4b4,0xb4b4b4,0x7a7a7a,0x555555,0x555555}};
        if(add("rodIron",7,iron))count++;
        if(add("rodSteel",9,steel))count++;
        if(add("ironRod",7,iron))count++;
        if(add("steelRod",9,steel))count++;
        return count;
    }
}
