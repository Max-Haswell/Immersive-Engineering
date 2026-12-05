/* Original 1.12.2 belljar geometry by BluSunrize; adapted for Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class TileRenderGardenCloche extends TileEntitySpecialRenderer
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/belljar_legacy.obj");
	@Override public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		TileEntityGardenCloche cloche = (TileEntityGardenCloche)tile;
		if (!cloche.isFullCloche()) return;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		GL11.glTranslated(x, y, z);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 0, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar.png");
		MODEL.renderOnly("base_a", "base_b");
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar_wood.png");
		MODEL.renderOnly("farmland");
		ClientUtils.bindTexture("immersiveengineering:textures/models/belljar.png");
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		MODEL.renderOnly("glass");
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
}
