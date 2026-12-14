package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/** Adapts exact vanilla shapeless recipes at the same index. */
public final class NexusVanillaCraftingSync {
    private NexusVanillaCraftingSync() {}
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int synchronize(NexusStackMapping mapping) {
        if(mapping==null)return 0;
        List recipes=CraftingManager.getInstance().getRecipeList();int count=0;
        for(int index=0;index<recipes.size();index++) {
            Object candidate=recipes.get(index);
            // ShapedRecipes can copy arbitrary input NBT into the output;
            // an ordinary Forge ore recipe cannot preserve that behavior.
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
