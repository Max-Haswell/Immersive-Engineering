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
	{ return tick(process,blueprint,index,inputs,output,energy,enabled,null); }

	public static AutoWorkbenchProcess.Result tick(AutoWorkbenchProcess process, final ItemStack blueprint, final int index,
			ItemStack[] inputs, ItemStack[] output, IEnergyStorage energy, boolean enabled, final AutoWorkbenchProcess.Context context)
	{
		if (process == null) throw new IllegalArgumentException("Missing workbench process");
		if (!enabled) return AutoWorkbenchProcess.Result.PAUSED;
		try
		{
		if (blueprint != null && blueprint.stackSize == 1 && blueprint.getItem() == IEContent.itemBlueprint
				&& blueprint.getItem() instanceof ItemEngineersBlueprint && index >= 0)
		{
			String[] categories = ((ItemEngineersBlueprint)blueprint.getItem()).getSubNames();
			int meta = blueprint.getItemDamage();
			if (categories != null && meta >= 0 && meta < categories.length && categories[meta] != null && !categories[meta].isEmpty())
			{
				final String category = categories[meta];
				BlueprintCraftingRecipe[] recipes = BlueprintCraftingRecipe.findRecipes(category);
				if (recipes != null && index < recipes.length && recipes[index] != null)
				{
					final BlueprintCraftingRecipe selected=recipes[index];
					final Object[] selectedInputs=selected.inputs; final ItemStack selectedOutput=selected.output;
					AutoWorkbenchProcess.Context guarded=context==null ? null : new AutoWorkbenchProcess.Context() {
						public AutoWorkbenchCompletionGuard capture(ItemStack product,ItemStack[] in,ItemStack[] out,IEnergyStorage power,int i)
						{ return context.capture(product,in,out,power,i); }
						public boolean valid(AutoWorkbenchCompletionGuard guard,ItemStack product,ItemStack[] in,ItemStack[] out,IEnergyStorage power,int i,int expectedEnergy)
						{
							String[] currentCategories=((ItemEngineersBlueprint)blueprint.getItem()).getSubNames();
							int currentMeta=blueprint.getItemDamage();
							BlueprintCraftingRecipe[] now=BlueprintCraftingRecipe.findRecipes(category);
							return currentCategories!=null && currentMeta>=0 && currentMeta<currentCategories.length
									&& category.equals(currentCategories[currentMeta])
									&& i==index && now!=null && index<now.length && now[index]==selected
									&& selected.inputs==selectedInputs && selected.output==selectedOutput
									&& context.valid(guard,product,in,out,power,i,expectedEnergy);
						}
					};
					return process.tick(category,index,selectedInputs,selectedOutput,inputs,output,energy,true,guarded);
				}
			}
		}
		return process.tick(null, -1, null, null, inputs, output, energy, true);
		}
		catch (RuntimeException failedLookup)
		{
			// Lookup happens before the process guard; invalidate any paid progress.
			return process.tick(null, -1, null, null, inputs, output, energy, true);
		}
	}
}
