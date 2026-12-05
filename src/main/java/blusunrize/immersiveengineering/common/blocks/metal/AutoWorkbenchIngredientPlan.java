package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.crafting.MixerIngredientAllocation;
import net.minecraft.item.ItemStack;

/** Non-mutating plan for one legacy blueprint recipe. */
public final class AutoWorkbenchIngredientPlan
{
	private AutoWorkbenchIngredientPlan() {}
	/** Unknown or missing recipe inputs fail closed. NBT matching follows the legacy blueprint API. */
	public static int[] plan(Object[] inputs, ItemStack[] slots)
	{
		if (inputs == null || inputs.length == 0 || inputs.length > 64 || slots == null || slots.length > 64) return null;
		int[] required = new int[inputs.length], available = new int[slots.length];
		boolean[][] matches = new boolean[inputs.length][slots.length];
		for (int i = 0; i < inputs.length; i++)
		{
			Object input = inputs[i];
			if (input instanceof ItemStack)
			{
				ItemStack stack = (ItemStack)input;
				if (stack.getItem() == null || stack.stackSize <= 0) return null;
				required[i] = stack.stackSize;
			}
			else if (input instanceof ArrayList && !((ArrayList<?>)input).isEmpty()) required[i] = 1;
			else return null;
			for (int j = 0; j < slots.length; j++)
				if (slots[j] != null && slots[j].getItem() != null && slots[j].stackSize > 0)
				{
					available[j] = slots[j].stackSize;
					matches[i][j] = ApiUtils.stackMatchesObject(slots[j], input);
				}
		}
		return MixerIngredientAllocation.allocate(required, available, matches);
	}
}
