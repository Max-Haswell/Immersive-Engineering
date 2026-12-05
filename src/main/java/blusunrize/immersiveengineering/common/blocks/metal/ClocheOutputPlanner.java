package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;

/** Simulate a complete harvest without modifying the inventory on failure. */
public final class ClocheOutputPlanner
{
	private ClocheOutputPlanner() {}
	public interface StackOps<T>
	{
		T copy(T stack);
		boolean matches(T a, T b);
		int size(T stack);
		int limit(T stack);
		void add(T stack, int amount);
	}
	public static <T> List<T> plan(List<T> current, List<T> products, StackOps<T> ops)
	{
		List<T> result = new ArrayList<T>();
		for (T stack : current) result.add(stack == null ? null : ops.copy(stack));
		for (T product : products)
		{
			if (product == null || ops.size(product) <= 0) return null;
			int target = -1, empty = -1;
			for (int i = 0; i < result.size(); i++)
			{
				T stack = result.get(i);
				if (stack == null) { if (empty < 0) empty = i; }
				else if (ops.matches(stack, product) && GardenClocheLogic.canFit(ops.size(stack), ops.size(product), Math.min(ops.limit(stack), ops.limit(product))))
				{ target = i; break; }
			}
			if (target >= 0) ops.add(result.get(target), ops.size(product));
			else if (empty >= 0 && GardenClocheLogic.canFit(0, ops.size(product), ops.limit(product))) result.set(empty, ops.copy(product));
			else return null;
		}
		return result;
	}
}
