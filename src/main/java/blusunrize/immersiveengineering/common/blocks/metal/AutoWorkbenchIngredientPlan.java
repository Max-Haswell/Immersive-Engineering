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
	public static int[] plan(Object[] inputs, ItemStack[] slots) { return plan(inputs,slots,null); }
	/** Exclude slots known to produce containers when seeking a complete alternative allocation. */
	static int[] plan(Object[] inputs, ItemStack[] slots, boolean[] excluded)
	{ return plan(inputs,slots,excluded,false); }
	static int[] plan(Object[] inputs, ItemStack[] slots, boolean[] excluded,boolean compact)
	{
		if (inputs == null || inputs.length == 0 || inputs.length > 64 || slots == null || slots.length > 64
				|| (excluded!=null && excluded.length!=slots.length)) return null;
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
			else if (input instanceof ArrayList && !((ArrayList<?>)input).isEmpty())
			{
				for(Object choice:(ArrayList<?>)input)
					if(!(choice instanceof ItemStack) || ((ItemStack)choice).getItem()==null || ((ItemStack)choice).stackSize<=0) return null;
				required[i] = 1;
			}
			else return null;
			for (int j = 0; j < slots.length; j++)
				if ((excluded==null || !excluded[j]) && slots[j] != null && slots[j].getItem() != null && slots[j].stackSize > 0)
				{
					available[j] = slots[j].stackSize;
					matches[i][j] = ApiUtils.stackMatchesObject(slots[j], input);
				}
		}
		return compact ? MixerIngredientAllocation.allocateCompact(required, available, matches)
				: MixerIngredientAllocation.allocate(required, available, matches);
	}
}
