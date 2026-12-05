package blusunrize.immersiveengineering.api.crafting;
import net.minecraft.item.ItemStack;
public class BlueprintCraftingRecipe {
    public ItemStack output; public Object[] inputs;
    public static BlueprintCraftingRecipe[] recipes = new BlueprintCraftingRecipe[0];
    public static BlueprintCraftingRecipe[] findRecipes(String category) { return category.equals("bullet") ? recipes : new BlueprintCraftingRecipe[0]; }
}
