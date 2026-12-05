/* Based on the mixer structure in Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.common.blocks.multiblocks;

/** Logical 3x3x3 layout, independent of world access and orientation. */
public final class MixerLayout
{
	public enum Part { EMPTY, LIGHT_ENGINEERING, REDSTONE_ENGINEERING, PIPE, SCAFFOLDING, SHEET_METAL, STEEL_FENCE }
	private MixerLayout() {}

	/** Height, length and width are relative to the centre (-1..1). */
	public static Part part(int h, int l, int w)
	{
		if (h < -1 || h > 1 || l < -1 || l > 1 || w < -1 || w > 1) throw new IllegalArgumentException("Outside mixer layout");
		if (h == -1)
		{
			if (l == -1 && w == -1) return Part.LIGHT_ENGINEERING;
			if ((l < 1 && w == 0) || (l == 0 && w == -1)) return Part.PIPE;
			return Part.SCAFFOLDING;
		}
		if (h == 0)
		{
			if (l < 1 && w == -1) return Part.LIGHT_ENGINEERING;
			if (l == -1 && w == 1) return Part.REDSTONE_ENGINEERING;
			if (l >= 0 && w >= 0) return Part.SHEET_METAL;
			return Part.EMPTY;
		}
		if (l == 0 && w == -1) return Part.STEEL_FENCE;
		if (l == 0 && w == 0) return Part.LIGHT_ENGINEERING;
		return Part.EMPTY;
	}
	/** Local coordinate to world offset: Forge sides north=2, south=3, west=4, east=5. */
	public static int[] offset(int h, int l, int w, int facing, boolean mirrored)
	{
		part(h, l, w); // validate even empty positions
		int width = mirrored ? -w : w;
		switch (facing)
		{
			case 2: return new int[]{width, h, -l};
			case 3: return new int[]{-width, h, l};
			case 4: return new int[]{-l, h, -width};
			case 5: return new int[]{l, h, width};
			default: throw new IllegalArgumentException("Mixer facing must be horizontal");
		}
	}
}
