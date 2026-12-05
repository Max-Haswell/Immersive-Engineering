/* Shield shader layers from Immersive Engineering 1.12.2 by BluSunrize. */
package blusunrize.immersiveengineering.api.shader;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Uses the 1.7.10 item atlas while preserving the original shield's layered textures. */
public final class ShaderCaseShield extends ShaderCase
{
	private final String additionalTexture;
	private IIcon base, overlay, extra, uncoloured;
	public ShaderCaseShield(String overlayType, int[] primary, int[] secondary, String additionalTexture)
	{
		super(overlayType, primary, primary, secondary, "immersiveengineering:shaders/shield_");
		this.additionalTexture = additionalTexture;
	}
	@Override public String getShaderType() { return "shield"; }
	@Override public int getPasses(ItemStack shader, ItemStack item, String part)
	{
		return "shield".equals(part) ? (additionalTexture == null ? 3 : 4) : 1;
	}
	@Override public IIcon getReplacementIcon(ItemStack shader, ItemStack item, String part, int pass)
	{
		if (!"shield".equals(part)) return uncoloured;
		if (pass == 0) return base;
		if (pass == 1) return overlay;
		if (additionalTexture != null && pass == 2) return extra;
		return uncoloured;
	}
	@Override public int[] getRGBAColourModifier(ItemStack shader, ItemStack item, String part, int pass)
	{
		if (!"shield".equals(part)) return defaultWhite;
		if (pass == 0) return colourPrimary;
		if (pass == 1) return colourSecondary;
		return additionalTexture != null && pass == 2 ? colourOverlay : defaultWhite;
	}
	@Override public void stichTextures(IIconRegister icons, int sheetID)
	{
		if (sheetID != 1) return;
		base = icons.registerIcon(baseTexturePath + "0");
		overlay = icons.registerIcon(baseTexturePath + "1_" + overlayType);
		uncoloured = icons.registerIcon(baseTexturePath + "uncoloured");
		if (additionalTexture != null) extra = icons.registerIcon(baseTexturePath + additionalTexture);
	}
	@Override public void modifyRender(ItemStack shader, ItemStack item, String part, int pass, boolean pre, boolean inventory) {}
}
