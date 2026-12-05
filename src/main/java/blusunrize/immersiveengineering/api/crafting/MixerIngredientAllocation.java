package blusunrize.immersiveengineering.api.crafting;

import java.util.Arrays;

/** Allocates quantities across overlapping ingredient alternatives without double consumption. */
public final class MixerIngredientAllocation
{
	private MixerIngredientAllocation() {}

	/** Returns the quantity used from each slot, or null when no allocation satisfies all inputs. */
	public static int[] allocate(int[] required, int[] available, boolean[][] matches)
	{
		if (required == null || available == null || matches == null || matches.length != required.length) return null;
		int ingredients = required.length, slots = available.length;
		if (ingredients > 64 || slots > 64) return null;
		int source = ingredients + slots, sink = source + 1, nodes = sink + 1;
		int[][] residual = new int[nodes][nodes];
		long total = 0;
		for (int i = 0; i < ingredients; i++)
		{
			if (required[i] <= 0 || matches[i] == null || matches[i].length != slots) return null;
			total += required[i];
			if (total > Integer.MAX_VALUE) return null;
			residual[source][i] = required[i];
			for (int j = 0; j < slots; j++) if (matches[i][j]) residual[i][ingredients+j] = required[i];
		}
		for (int j = 0; j < slots; j++)
		{
			if (available[j] < 0) return null;
			residual[ingredients+j][sink] = available[j];
		}
		int flow = 0;
		int[] parent = new int[nodes], queue = new int[nodes];
		while (flow < total)
		{
			Arrays.fill(parent, -1); parent[source] = source;
			int head = 0, tail = 0; queue[tail++] = source;
			while (head < tail && parent[sink] < 0)
			{
				int from = queue[head++];
				for (int to = 0; to < nodes; to++)
					if (parent[to] < 0 && residual[from][to] > 0)
					{
						parent[to] = from; queue[tail++] = to;
					}
			}
			if (parent[sink] < 0) return null;
			int amount = Integer.MAX_VALUE;
			for (int v = sink; v != source; v = parent[v]) amount = Math.min(amount, residual[parent[v]][v]);
			for (int v = sink; v != source; v = parent[v]) { residual[parent[v]][v] -= amount; residual[v][parent[v]] += amount; }
			flow += amount;
		}
		int[] used = new int[slots];
		for (int j = 0; j < slots; j++) used[j] = residual[sink][ingredients+j];
		return used;
	}
}
