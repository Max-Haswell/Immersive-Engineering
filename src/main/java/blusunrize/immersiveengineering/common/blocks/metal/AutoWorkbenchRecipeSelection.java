package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.ItemStack;

/** Resolve the selected recipe from the installed legacy blueprint, never from a client-provided category. */
public final class AutoWorkbenchRecipeSelection
{
	private AutoWorkbenchRecipeSelection() {}
	public static AutoWorkbenchProcess.Result tick(AutoWorkbenchProcess process, ItemStack blueprint, int index,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled)
	{
		if (process == null) throw new IllegalArgumentException("Missing workbench process");
		if (!enabled) return AutoWorkbenchProcess.Result.PAUSED;
		if (blueprint != null && blueprint.stackSize == 1 && blueprint.getItem() == IEContent.itemBlueprint
				&& blueprint.getItem() instanceof ItemEngineersBlueprint && index >= 0)
		{
			String[] categories = ((ItemEngineersBlueprint)blueprint.getItem()).getSubNames();
			int meta = blueprint.getItemDamage();
			if (categories != null && meta >= 0 && meta < categories.length && categories[meta] != null && !categories[meta].isEmpty())
			{
				String category = categories[meta];
				BlueprintCraftingRecipe[] recipes = BlueprintCraftingRecipe.findRecipes(category);
				if (recipes != null && index < recipes.length && recipes[index] != null)
					return process.tick(category, index, recipes[index].inputs, recipes[index].output, inputs, output, energy, true);
			}
		}
		return process.tick(null, -1, null, null, inputs, output, energy, true);
	}
}
