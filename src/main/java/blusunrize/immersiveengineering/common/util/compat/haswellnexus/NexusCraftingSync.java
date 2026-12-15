package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import blusunrize.immersiveengineering.common.crafting.RecipeShapedArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Adapts known Forge ore recipes in place; custom/vanilla recipe implementations are left alone. */
public final class NexusCraftingSync {
    private NexusCraftingSync() {}
    private static Object alternative(NexusStackMapping mapping,Object input) {
        if(!(input instanceof ItemStack) || !mapping.isSource((ItemStack)input))return input;
        ItemStack old=(ItemStack)input, converted=mapping.replacement(old);
        if(converted==null)return null;
        ArrayList<ItemStack> alternatives=new ArrayList<ItemStack>();
        alternatives.add(old.copy());alternatives.add(converted);
        return alternatives;
    }
    /** IE's explicit list ingredients are copied at construction. Never detach a live OreDictionary list. */
    private static Object ieListAlternative(NexusStackMapping mapping,Object value) {
        if(!(value instanceof ArrayList))return value;
        for(String name:OreDictionary.getOreNames()) if(OreDictionary.getOres(name)==value)return value;
        ArrayList<?> list=(ArrayList<?>)value;
        if(list.isEmpty() || list.size()>256)return value;
        ArrayList<ItemStack> adjusted=new ArrayList<ItemStack>();
        for(Object entry:list) {
            if(!(entry instanceof ItemStack))return value;
            adjusted.add((ItemStack)entry);
        }
        boolean changed=false;
        for(Object entry:list) {
            ItemStack old=(ItemStack)entry;
            if(!mapping.isSource(old))continue;
            ItemStack converted=mapping.replacement(old);
            if(converted==null)continue;
            boolean present=false;
            for(ItemStack other:adjusted)
                if(other.getItem()==converted.getItem() && other.getItemDamage()==converted.getItemDamage() && !other.hasTagCompound()) { present=true;break; }
            if(!present) { adjusted.add(converted);changed=true; }
        }
        return changed?adjusted:value;
    }
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        int changed=0;
        for(Object candidate:CraftingManager.getInstance().getRecipeList()) {
            if(candidate==null)continue;
            Class<?> type=candidate.getClass();
            boolean shaped=type==ShapedOreRecipe.class || type==RecipeShapedArrayList.class;
            if(!shaped && type!=ShapelessOreRecipe.class)continue;
            IRecipe recipe=(IRecipe)candidate;
            try {
                ItemStack oldOutput=recipe.getRecipeOutput();
                boolean replaceOutput=mapping.isSource(oldOutput);
                ItemStack newOutput=replaceOutput?mapping.replacement(oldOutput):oldOutput;
                if(replaceOutput && newOutput==null)continue;
                Object[] input=shaped?((ShapedOreRecipe)candidate).getInput():((ShapelessOreRecipe)candidate).getInput().toArray();
                Object[] adjusted=input.clone();boolean changedInput=false,invalid=false;
                for(int i=0;i<input.length;i++) {
                    Object next=alternative(mapping,input[i]);
                    if(next==input[i] && type==RecipeShapedArrayList.class)next=ieListAlternative(mapping,input[i]);
                    if(next==null && input[i]!=null){invalid=true;break;}
                    if(next!=input[i]){adjusted[i]=next;changedInput=true;}
                }
                if(invalid || (!replaceOutput && !changedInput))continue;
                Field outputField=null;
                if(replaceOutput){outputField=(shaped?ShapedOreRecipe.class:ShapelessOreRecipe.class).getDeclaredField("output");outputField.setAccessible(true);}
                if(replaceOutput)outputField.set(candidate,newOutput);
                if(changedInput) {
                    if(shaped)System.arraycopy(adjusted,0,((ShapedOreRecipe)candidate).getInput(),0,adjusted.length);
                    else {
                        List<Object> list=((ShapelessOreRecipe)candidate).getInput();
                        for(int i=0;i<adjusted.length;i++)if(adjusted[i]!=input[i])list.set(i,adjusted[i]);
                    }
                }
                changed++;
            } catch(ReflectiveOperationException failure) {
                // Do not change the recipe when the expected Forge implementation is unavailable.
            } catch(SecurityException failure) {
                // Reflection can be restricted in hardened environments.
            }
        }
        return changed;
    }
}
