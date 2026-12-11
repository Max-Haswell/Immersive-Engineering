package blusunrize.immersiveengineering.common.util.compat.minetweaker;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.util.IELogger;
import cpw.mods.fml.relauncher.ReflectionHelper;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
import minetweaker.api.item.IngredientStack;
import minetweaker.api.oredict.IOreDictEntry;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/** Recipe editing without changing legacy blueprint category metadata. */
@ZenClass("mods.immersiveengineering.Blueprint")
public final class Blueprint {
    private Blueprint() {}
    @ZenMethod public static void addRecipe(String category, IItemStack result, IIngredient[] ingredients) {
        if(category==null || !BlueprintCraftingRecipe.blueprintCategories.contains(category) || result==null || ingredients==null || ingredients.length==0 || ingredients.length>64) {
            IELogger.error("[Blueprint] Existing category, output and 1-64 ingredients required"); return;
        }
        ItemStack output=MTHelper.toStack(result);
        if(output==null || output.getItem()==null || output.stackSize<=0 || output.stackSize>output.getMaxStackSize() || output.getItemDamage()<0 || output.getItemDamage()==OreDictionary.WILDCARD_VALUE) {
            IELogger.error("[Blueprint] Invalid output"); return;
        }
        List<Object> inputs=new ArrayList<Object>();
        for(IIngredient ingredient:ingredients) {
            IIngredient base=ingredient; int amount=1;
            if(ingredient!=null && ingredient.getClass()==IngredientStack.class) {
                amount=ingredient.getAmount();
                try { base=ReflectionHelper.getPrivateValue(IngredientStack.class,(IngredientStack)ingredient,"ingredient"); }
                catch(RuntimeException ex) { IELogger.error("[Blueprint] Cannot read ingredient"); return; }
            }
            if(amount<=0 || amount>64 || (!(base instanceof IItemStack) && !(base instanceof IOreDictEntry))) {
                IELogger.error("[Blueprint] Unsupported ingredient"); return;
            }
            Object value=MTHelper.toObject(base);
            if(value instanceof ItemStack) {
                ItemStack stack=((ItemStack)value).copy(); if(base!=ingredient) stack.stackSize=amount;
                if(stack.getItem()==null || stack.stackSize<=0 || stack.stackSize>64 || stack.getItemDamage()<0 || stack.hasTagCompound()) {
                    IELogger.error("[Blueprint] Invalid or NBT-sensitive ingredient"); return;
                }
                inputs.add(stack);
            } else if(value instanceof String) {
                String name=(String)value;
                if(name.length()==0 || !name.equals(name.trim()) || OreDictionary.getOres(name).isEmpty() || amount>64-inputs.size()) {
                    IELogger.error("[Blueprint] Missing ore entry or too many ingredients"); return;
                }
                for(ItemStack stack:OreDictionary.getOres(name))
                    if(stack==null || stack.getItem()==null || stack.stackSize<=0 || stack.hasTagCompound()) {
                        IELogger.error("[Blueprint] Invalid or NBT-sensitive ore variant"); return;
                    }
                for(int i=0;i<amount;i++) inputs.add(name);
            } else { IELogger.error("[Blueprint] Invalid ingredient"); return; }
            if(inputs.size()>64) { IELogger.error("[Blueprint] Too many ingredients"); return; }
        }
        BlueprintCraftingRecipe recipe=new BlueprintCraftingRecipe(output.copy(),inputs.toArray(new Object[inputs.size()]));
        for(Object input:recipe.inputs) if(input==null || (input instanceof List && ((List<?>)input).isEmpty())) {
            IELogger.error("[Blueprint] Ingredient unavailable"); return;
        }
        MineTweakerAPI.apply(new Add(category,recipe));
    }
    @ZenMethod public static void removeRecipe(IItemStack result) {
        if(result==null) return;
        ItemStack stack=MTHelper.toStack(result);
        if(stack==null || stack.getItem()==null || stack.stackSize<=0 || stack.getItemDamage()<0 || stack.getItemDamage()==OreDictionary.WILDCARD_VALUE) {
            IELogger.error("[Blueprint] Removal requires concrete output"); return;
        }
        MineTweakerAPI.apply(new Remove(stack.copy(),null));
    }
    @ZenMethod public static void removeCategory(String category) {
        if(category==null || !BlueprintCraftingRecipe.blueprintCategories.contains(category)) { IELogger.error("[Blueprint] Unknown category"); return; }
        MineTweakerAPI.apply(new Remove(null,category));
    }
    @ZenMethod public static void removeAll() { MineTweakerAPI.apply(new Remove(null,null)); }
    private static boolean contains(List<BlueprintCraftingRecipe> list,BlueprintCraftingRecipe recipe) {
        for(BlueprintCraftingRecipe r:list) if(r==recipe) return true; return false;
    }
    private static final class Add implements IUndoableAction {
        final String category; final BlueprintCraftingRecipe recipe; boolean applied;
        Add(String c,BlueprintCraftingRecipe r) { category=c; recipe=r; }
        public void apply() { if(!applied && BlueprintCraftingRecipe.blueprintCategories.contains(category)) {
            List<BlueprintCraftingRecipe> list=BlueprintCraftingRecipe.recipeList.get(category);
            if(!contains(list,recipe)) { list.add(recipe); applied=true; }
        } }
        public void undo() { if(applied) { List<BlueprintCraftingRecipe> list=BlueprintCraftingRecipe.recipeList.get(category);
            for(int i=0;i<list.size();i++) if(list.get(i)==recipe) { list.remove(i); break; } applied=false; } }
        public boolean canUndo(){return true;} public String describe(){return "Adding Blueprint recipe";}
        public String describeUndo(){return "Removing Blueprint recipe";} public Object getOverrideKey(){return null;}
    }
    private static final class Entry {
        final String category; final int index; final BlueprintCraftingRecipe recipe;
        Entry(String c,int i,BlueprintCraftingRecipe r){category=c;index=i;recipe=r;}
    }
    private static final class Remove implements IUndoableAction {
        final ItemStack output; final String category; List<Entry> removed;
        Remove(ItemStack o,String c){output=o;category=c;}
        public void apply() {
            if(removed!=null) return; removed=new ArrayList<Entry>();
            for(String key:new LinkedHashSet<String>(BlueprintCraftingRecipe.blueprintCategories)) {
                if(category!=null && !category.equals(key)) continue;
                List<BlueprintCraftingRecipe> list=BlueprintCraftingRecipe.recipeList.get(key);
                for(int i=0;i<list.size();) {
                    BlueprintCraftingRecipe r=list.get(i);
                    if(r!=null && (output==null || (r.output!=null && r.output.isItemEqual(output) && ItemStack.areItemStackTagsEqual(r.output,output)))) {
                        removed.add(new Entry(key,i,r)); list.remove(i);
                    } else i++;
                }
            }
        }
        public void undo() { if(removed!=null) {
            for(int i=removed.size()-1;i>=0;i--) { Entry e=removed.get(i); List<BlueprintCraftingRecipe> list=BlueprintCraftingRecipe.recipeList.get(e.category);
                if(!contains(list,e.recipe)) list.add(Math.min(e.index,list.size()),e.recipe);
            } removed=null;
        } }
        public boolean canUndo(){return true;} public String describe(){return "Removing Blueprint recipes";}
        public String describeUndo(){return "Restoring Blueprint recipes";} public Object getOverrideKey(){return null;}
    }
}
