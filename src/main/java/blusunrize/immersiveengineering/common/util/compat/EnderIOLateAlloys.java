package blusunrize.immersiveengineering.common.util.compat;

import java.util.List;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Retry Ender IO's ordinary alloy recipes once optional ores have finished registering. */
public final class EnderIOLateAlloys {
    private EnderIOLateAlloys() {}
    private static List<ItemStack> entries(String name) {
        if(!OreDictionary.doesOreNameExist(name))return null;
        List<ItemStack> list=OreDictionary.getOres(name);
        if(list==null || list.isEmpty() || list.size()>8)return null;
        for(ItemStack s:list)if(s==null || s.getItem()==null || s.stackSize<=0)return null;
        return list;
    }
    private static boolean conflicts(ItemStack input, List<ItemStack>[] options, ItemStack[] selected, int index) {
        if(index==options.length) {
            ItemStack[] sample=new ItemStack[selected.length];
            for(int i=0;i<sample.length;i++)sample[i]=selected[i].copy();
            return ArcFurnaceRecipe.findRecipe(input.copy(),sample)!=null;
        }
        for(ItemStack choice:options[index]) {
            selected[index]=choice.copy();selected[index].stackSize=1;
            if(conflicts(input,options,selected,index+1))return true;
        }
        return false;
    }
    @SuppressWarnings("unchecked")
    private static boolean add(String result,String input,Object[] additives,int time) {
        List<ItemStack> outputs=entries(result),inputs=entries(input);
        if(outputs==null || inputs==null)return false;
        ItemStack output=IEApi.getPreferredOreStack(result);
        if(output==null || output.getItem()==null || output.stackSize<=0 || output.getMaxStackSize()<1)return false;
        List<ItemStack>[] options=(List<ItemStack>[])new List<?>[additives.length];
        for(int i=0;i<additives.length;i++) {
            if(additives[i] instanceof String) options[i]=entries((String)additives[i]);
            else if(additives[i] instanceof ItemStack) {
                ItemStack stack=(ItemStack)additives[i];
                if(stack.getItem()==null || stack.stackSize!=1)return false;
                options[i]=java.util.Collections.singletonList(stack);
            }
            if(options[i]==null)return false;
        }
        for(ItemStack sample:inputs)
            if(conflicts(sample,options,new ItemStack[options.length],0))return false;
        output=output.copy();output.stackSize=1;
        ArcFurnaceRecipe.addRecipe(output,input,null,time,512,additives).setSpecialRecipeType("Alloying");
        return true;
    }
    public static int register() {
        int count=0;
        for(String base:new String[]{"ingotIron","dustIron"}) {
            if(add("ingotElectricalSteel",base,new Object[]{"dustCoal","itemSilicon"},400))count++;
            if(add("ingotConductiveIron",base,new Object[]{"dustRedstone"},100))count++;
        }
        for(String base:new String[]{"ingotGold","dustGold"}) {
            if(add("ingotEnergeticAlloy",base,new Object[]{"dustRedstone","dustGlowstone"},200))count++;
            if(add("ingotSoularium",base,new Object[]{new ItemStack(Blocks.soul_sand)},200))count++;
        }
        for(String base:new String[]{"ingotEnergeticAlloy","dustEnergeticAlloy"})
            if(add("ingotPhasedGold",base,new Object[]{"dustEnderPearl"},200))count++;
        for(String base:new String[]{"ingotIron","dustIron"})
            if(add("ingotPhasedIron",base,new Object[]{"dustEnderPearl"},200))count++;
        return count;
    }
}
