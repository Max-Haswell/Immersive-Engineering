/* Original mixer and agitator geometry by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class TileRenderMixer extends TileEntitySpecialRenderer
{
	private static final WavefrontObject BASE = ClientUtils.getModel("immersiveengineering:models/mixer/mixer.obj");
	private static final WavefrontObject MIRRORED = ClientUtils.getModel("immersiveengineering:models/mixer/mixer_mirrored.obj");
	private static final WavefrontObject AGITATOR = ClientUtils.getModel("immersiveengineering:models/mixer/mixer_agitator.obj");
	static void renderModel(boolean mirrored) { renderModel(mirrored, 0); }
	static void renderModel(boolean mirrored, float angle)
	{
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_mixer.png");
		(mirrored ? MIRRORED : BASE).renderOnly("base");
		GL11.glPushMatrix();
		try
		{
			GL11.glTranslated(.5, 0, .5);
			GL11.glRotatef(angle, 0, 1, 0);
			GL11.glTranslated(-.5, 0, -.5);
			AGITATOR.renderOnly("agitator");
		}
		finally { GL11.glPopMatrix(); }
	}
	@Override public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		if (!(tile instanceof TileEntityMixer)) return;
		TileEntityMixer mixer = (TileEntityMixer)tile;
		if (mixer.formed && mixer.pos != TileEntityMixer.MASTER) return;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		try
		{
			if (!mixer.formed)
			{
				// Visible diagnostic miniature for old /give parts, not a working machine.
				GL11.glTranslated(x+.35,y+.30,z+.35); GL11.glScalef(.30f,.30f,.30f);
			}
			else
			{
				GL11.glTranslated(x+.5, y, z+.5);
				GL11.glRotatef(mixer.facing == 3 ? 180 : mixer.facing == 4 ? 90 : mixer.facing == 5 ? -90 : 0, 0, 1, 0);
				GL11.glTranslated(-.5, 0, -.5);
			}
			GL11.glColor4f(1, 1, 1, 1); renderModel(mixer.formed && mixer.mirrored, mixer.formed ? mixer.getAgitatorAngle(partialTicks) : 0);
		}
		finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
	}
}
