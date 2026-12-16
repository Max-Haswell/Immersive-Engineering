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
    /** Preserve earlier recipes while retaining free, exact ore alternatives on partial conflicts. */
    static boolean addOreRecipe(String name,List<ItemStack> inputs,ItemStack mold,ItemStack output,int energy,int count) {
        boolean conflict=false;
        for(ItemStack stack:inputs)if(MetalPressRecipe.findRecipe(mold,stack,false)!=null)conflict=true;
        if(!conflict) {
            MetalPressRecipe.addRecipe(output.copy(),name,mold,energy).setInputSize(count);
            return true;
        }
        boolean added=false;
        for(ItemStack stack:inputs) {
            if(stack.hasTagCompound() || stack.getItemDamage()==OreDictionary.WILDCARD_VALUE
                    || MetalPressRecipe.findRecipe(mold,stack,false)!=null)continue;
            ItemStack exact=stack.copy();exact.stackSize=1;
            MetalPressRecipe.addRecipe(output.copy(),exact,mold,energy).setInputSize(count);
            added=true;
        }
        return added;
    }
    public static boolean registerBullet() {
        if(IEContent.itemMold==null || IEContent.itemBullet==null)return false;
        List<ItemStack> inputs=choices("ingotCopper");ItemStack mold=new ItemStack(IEContent.itemMold,1,BULLET_MOLD);
        if(inputs==null)return false;
        return addOreRecipe("ingotCopper",inputs,mold,new ItemStack(IEContent.itemBullet,2,0),2400,1);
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
            ItemStack output=IEApi.getPreferredOreStack(wireName);
            if(!valid(output) || output.getMaxStackSize()<2)continue;
            output=output.copy();output.stackSize=2;
            addOreRecipe(inputName,inputs,mold,output,2400,1);
        }
        return centers;
    }
}
