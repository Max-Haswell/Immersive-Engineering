/* Structure adapted from Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.multiblocks;

/** Logical 2x3x3 blueprint; origin is the upper, front, centre block. */
public final class AutoWorkbenchLayout
{
	public enum Part { REDSTONE_ENGINEERING, LIGHT_ENGINEERING, HEAVY_ENGINEERING, SCAFFOLDING, TREATED_SLAB, CONVEYOR }
	private AutoWorkbenchLayout() {}
	public static Part part(int h, int l, int w)
	{
		if (h < -1 || h > 0 || l < 0 || l > 2 || w < -1 || w > 1) throw new IllegalArgumentException("Outside auto workbench layout");
		if (h == -1 && l == 0 && w == 0) return Part.REDSTONE_ENGINEERING;
		if (w == -1 && l < 2) return Part.LIGHT_ENGINEERING;
		if (w == 1 && l == 2) return Part.HEAVY_ENGINEERING;
		if (h == -1) return Part.SCAFFOLDING;
		return l == 0 ? Part.TREATED_SLAB : Part.CONVEYOR;
	}
	/** Position 13 is the master in the middle of the upper layer. */
	public static int[] partOffset(int position, int facing, boolean mirrored)
	{
		if (position < 0 || position >= 18) throw new IllegalArgumentException("Invalid position");
		int[] part = offset(position/9-1, position%9/3, position%3-1, facing, mirrored);
		int[] centre = offset(0, 1, 0, facing, mirrored);
		return new int[]{part[0]-centre[0], part[1]-centre[1], part[2]-centre[2]};
	}
	/** Four Forge horizontal directions; width is mirrored around the centre. */
	public static int[] offset(int h, int l, int w, int facing, boolean mirrored)
	{
		part(h,l,w);
		int width = mirrored ? -w : w;
		switch (facing)
		{
			case 2: return new int[]{width, h, -l};
			case 3: return new int[]{-width, h, l};
			case 4: return new int[]{-l, h, -width};
			case 5: return new int[]{l, h, width};
			default: throw new IllegalArgumentException("Horizontal facing required");
		}
	}
}
