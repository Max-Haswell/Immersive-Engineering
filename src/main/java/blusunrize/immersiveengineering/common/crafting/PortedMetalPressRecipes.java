package blusunrize.immersiveengineering.common.crafting;

import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Bullet-casing and ore-dictionary wire molds from the later metal press. */
public final class PortedMetalPressRecipes {
    public static final int BULLET_MOLD=3, WIRE_MOLD=4;
    private PortedMetalPressRecipes() {}
    private static boolean valid(ItemStack s) {return s!=null && s.getItem()!=null && s.stackSize>0;}
    private static List<ItemStack> choices(String name) {
        if(!OreDictionary.doesOreNameExist(name))return null;
        List<ItemStack> list=OreDictionary.getOres(name);
        if(list==null || list.isEmpty())return null;
        for(ItemStack stack:list)if(!valid(stack))return null;
        return list;
    }
    private static boolean available(ItemStack mold,List<ItemStack> inputs) {
        for(ItemStack stack:inputs)if(MetalPressRecipe.findRecipe(mold,stack,false)!=null)return false;
        return true;
    }
    public static boolean registerBullet() {
        if(IEContent.itemMold==null || IEContent.itemBullet==null)return false;
        List<ItemStack> inputs=choices("ingotCopper");ItemStack mold=new ItemStack(IEContent.itemMold,1,BULLET_MOLD);
        if(inputs==null || !available(mold,inputs))return false;
        MetalPressRecipe.addRecipe(new ItemStack(IEContent.itemBullet,2,0),"ingotCopper",mold,2400);
        return true;
    }
    /** Returns wire mold centers even when another press recipe already has priority. */
    public static List<ItemStack> registerWires() {
        ArrayList<ItemStack> centers=new ArrayList<ItemStack>();
        if(IEContent.itemMold==null)return centers;
        ItemStack mold=new ItemStack(IEContent.itemMold,1,WIRE_MOLD);
        for(String wireName:OreDictionary.getOreNames()) {
            if(wireName==null || !wireName.startsWith("wire") || wireName.length()==4)continue;
            String inputName="ingot"+wireName.substring(4);
            List<ItemStack> wires=choices(wireName),inputs=choices(inputName);
            if(wires==null || inputs==null)continue;
            // A mod-provided press recipe must not suppress the mold's crafting centers.
            for(ItemStack wire:wires){ItemStack center=wire.copy();center.stackSize=1;centers.add(center);}
            if(!available(mold,inputs))continue;
            ItemStack output=IEApi.getPreferredOreStack(wireName);
            if(!valid(output) || output.getMaxStackSize()<2)continue;
            output=output.copy();output.stackSize=2;
            MetalPressRecipe.addRecipe(output,inputName,mold,2400);
        }
        return centers;
    }
}
