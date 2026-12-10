package blusunrize.immersiveengineering.api.crafting;

import java.util.Arrays;

/** Allocates quantities across overlapping ingredient alternatives without double consumption. */
public final class MixerIngredientAllocation
{
	private MixerIngredientAllocation() {}

	/** Stable smaller-stack preference, preserving a complete allocation for overlapping inputs. */
	public static int[] allocateCompact(int[] required,int[] available,boolean[][] matches)
	{
		if(required==null || available==null || matches==null || required.length>64 || available.length>64 || matches.length!=required.length) return null;
		int n=available.length;int[] order=new int[n], sorted=new int[n];
		for(int i=0;i<n;i++) { if(available[i]<0)return null;order[i]=i; }
		for(int i=1;i<n;i++)
		{
			int slot=order[i], j=i-1, count=available[slot]==0?Integer.MAX_VALUE:available[slot];
			while(j>=0 && (available[order[j]]==0?Integer.MAX_VALUE:available[order[j]])>count)
			{ order[j+1]=order[j];j--; }
			order[j+1]=slot;
		}
		boolean[][] ordered=new boolean[required.length][n];
		for(int i=0;i<required.length;i++)
		{
			if(matches[i]==null || matches[i].length!=n)return null;
			for(int j=0;j<n;j++)ordered[i][j]=matches[i][order[j]];
		}
		for(int j=0;j<n;j++)sorted[j]=available[order[j]];
		int[] allocated=allocate(required,sorted,ordered);if(allocated==null)return null;
		int[] result=new int[n];for(int j=0;j<n;j++)result[order[j]]=allocated[j];return result;
	}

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
