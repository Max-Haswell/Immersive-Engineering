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
		void setSize(T stack, int size);
	}
	public static <T> List<T> plan(List<T> current, List<T> products, StackOps<T> ops)
	{
		if (current == null || products == null || ops == null) return null;
		List<T> result = new ArrayList<T>();
		for (T stack : current)
		{
			if (stack != null && (ops.size(stack) <= 0 || ops.limit(stack) <= 0 || ops.size(stack) > ops.limit(stack))) return null;
			result.add(stack == null ? null : ops.copy(stack));
		}
		for (T product : products)
		{
			if (product == null || ops.size(product) <= 0 || ops.limit(product) <= 0) return null;
			int remaining = ops.size(product);
			// Partially fill compatible stacks first; a harvest need not fit in a single slot.
			for (int i=0; i<result.size() && remaining>0; i++)
			{
				T stack=result.get(i);
				if (stack == null || !ops.matches(stack,product)) continue;
				int limit=Math.min(ops.limit(stack),ops.limit(product));
				int count=Math.min(remaining,Math.max(0,limit-ops.size(stack)));
				// A mod item can have a smaller limit only at certain stack sizes.
				// Try smaller bounded inserts rather than treating the whole slot as full.
				for(int attempts=0;count>0 && attempts<64;count--,attempts++)
				{
					T merged=ops.copy(stack); ops.add(merged,count);
					if (ops.size(merged)!=ops.size(stack)+count || ops.limit(merged)<ops.size(merged)) continue;
					result.set(i,merged); remaining-=count; break;
				}
			}
			for (int i=0; i<result.size() && remaining>0; i++)
				if (result.get(i)==null)
				{
					int count=Math.min(remaining,ops.limit(product));
					boolean inserted=false;
					for(int attempts=0;count>0 && attempts<64;count--,attempts++)
					{
						T split=ops.copy(product); ops.setSize(split,count);
						if (ops.size(split)!=count || ops.limit(split)<count) continue;
						result.set(i,split); remaining-=count; inserted=true; break;
					}
					if(!inserted)return null;
				}
			if (remaining>0) return null;
		}
		return result;
	}
}
