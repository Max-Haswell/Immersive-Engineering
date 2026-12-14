package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.energy.ThermoelectricHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Use Et Futurum Requiem's 1.7.10 magma block for the original 1300 K source. */
public final class EtFuturumThermoelectric {
    private EtFuturumThermoelectric() {}
    public static boolean register() {
        Block magma=GameRegistry.findBlock("etfuturum","magma");
        if(magma==null || Item.getItemFromBlock(magma)==null || ThermoelectricHandler.getTemperature(magma,0)>=0)return false;
        String name=ApiUtils.nameFromStack(new ItemStack(magma,1,0));
        if(name==null || name.length()==0)return false;
        ThermoelectricHandler.registerSourceInKelvin(name+"::0",1300);
        return true;
    }
}
