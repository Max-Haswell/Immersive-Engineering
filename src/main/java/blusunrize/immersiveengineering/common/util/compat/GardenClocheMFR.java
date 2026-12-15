package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemStack;

/** MineFactory Reloaded 1.7.10 industrial fertilizer, resolved without linking its classes. */
public final class GardenClocheMFR
{
    private GardenClocheMFR() {}
    public static boolean register()
    {
        ItemStack fertilizer=GameRegistry.findItemStack("MineFactoryReloaded","fertilizer",1);
        if(fertilizer==null || fertilizer.getItem()==null || fertilizer.stackSize!=1
                || fertilizer.getItemDamage()!=0 || fertilizer.hasTagCompound())return false;
        GardenClocheFertilizer.registerExactIfAbsent(fertilizer,1.25f);
        return true;
    }
}
