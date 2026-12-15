package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import java.lang.reflect.Field;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Adapts exact vanilla recipes at the same index; NBT-copy shaped recipes are skipped. */
public final class NexusVanillaCraftingSync {
    private NexusVanillaCraftingSync() {}
    /** Fail closed if the NBT-copy flag cannot be reliably inspected. */
    private static boolean plainShaped(ShapedRecipes recipe) {
        try {
            Field field=ShapedRecipes.class.getDeclaredField("field_92101_f");
            if(field.getType()!=boolean.class)return false;
            field.setAccessible(true);
            return !field.getBoolean(recipe);
        } catch(Exception failure) { return false; }
    }
    private static ShapedOreRecipe shaped(NexusStackMapping mapping,ShapedRecipes recipe) {
        if(!plainShaped(recipe) || recipe.recipeWidth<1 || recipe.recipeWidth>3 || recipe.recipeHeight<1 || recipe.recipeHeight>3
                || recipe.recipeItems==null || recipe.recipeItems.length!=recipe.recipeWidth*recipe.recipeHeight)return null;
        ItemStack original=recipe.getRecipeOutput();
        ItemStack result=mapping.isSource(original)?mapping.replacement(original):original;
        if(result==null || result.getItem()==null)return null;
        ItemStack[] inputs=recipe.recipeItems;Object[] adjusted=new Object[inputs.length];boolean changed=result!=original;
        for(int i=0;i<inputs.length;i++) {
            adjusted[i]=inputs[i];
            if(mapping.isSource(inputs[i])) {
                ItemStack target=mapping.replacement(inputs[i]);if(target==null)return null;
                ArrayList<ItemStack> options=new ArrayList<ItemStack>();options.add(inputs[i].copy());options.add(target);
                adjusted[i]=options;changed=true;
            }
        }
        if(!changed)return null;
        String[] rows=new String[recipe.recipeHeight];ArrayList<Object> args=new ArrayList<Object>();
        for(int y=0;y<rows.length;y++) {
            StringBuilder row=new StringBuilder();
            for(int x=0;x<recipe.recipeWidth;x++){int i=y*recipe.recipeWidth+x;row.append(inputs[i]==null?' ':(char)('a'+i));}
            rows[y]=row.toString();
        }
        args.add(rows);
        for(int i=0;i<inputs.length;i++)if(inputs[i]!=null){args.add(Character.valueOf((char)('a'+i)));args.add(inputs[i]);}
        ShapedOreRecipe replacement=new ShapedOreRecipe(result,args.toArray());
        Object[] slots=replacement.getInput();
        for(int i=0;i<adjusted.length;i++)if(adjusted[i]!=inputs[i])slots[i]=adjusted[i];
        return replacement;
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        List recipes=CraftingManager.getInstance().getRecipeList();int count=0;
        for(int index=0;index<recipes.size();index++) {
            Object candidate=recipes.get(index);
            if(candidate!=null && candidate.getClass()==ShapedRecipes.class) {
                ShapedOreRecipe replacement=shaped(mapping,(ShapedRecipes)candidate);
                if(replacement!=null){recipes.set(index,replacement);count++;}
                continue;
            }
            if(candidate==null || candidate.getClass()!=ShapelessRecipes.class)continue;
            ShapelessRecipes recipe=(ShapelessRecipes)candidate;
            ItemStack original=recipe.getRecipeOutput();
            ItemStack result=mapping.isSource(original)?mapping.replacement(original):original;
            if(result==null || result.getItem()==null || recipe.recipeItems==null || recipe.recipeItems.isEmpty() || recipe.recipeItems.size()>9)continue;
            Object[] inputs=new Object[recipe.recipeItems.size()];
            Object[] adjusted=new Object[inputs.length];boolean changed=result!=original,bad=false;
            for(int i=0;i<inputs.length;i++) {
                Object entry=recipe.recipeItems.get(i);
                if(!(entry instanceof ItemStack)){bad=true;break;}
                ItemStack stack=(ItemStack)entry;inputs[i]=stack;adjusted[i]=stack;
                if(mapping.isSource(stack)) {
                    ItemStack target=mapping.replacement(stack);
                    if(target==null){bad=true;break;}
                    ArrayList<ItemStack> options=new ArrayList<ItemStack>();options.add(stack.copy());options.add(target);
                    adjusted[i]=options;changed=true;
                }
            }
            if(bad || !changed)continue;
            ShapelessOreRecipe replacement=new ShapelessOreRecipe(result,inputs);
            List<Object> entries=replacement.getInput();
            for(int i=0;i<adjusted.length;i++)if(adjusted[i]!=inputs[i])entries.set(i,adjusted[i]);
            recipes.set(index,replacement);count++;
        }
        return count;
    }
}
