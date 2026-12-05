/* Original fluorescent_tube.obj by BluSunrize, IE 1.12.2. */
package blusunrize.immersiveengineering.client.render;
import blusunrize.immersiveengineering.client.ClientUtils;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

final class FluorescentTubeModel
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/fluorescent_tube.obj");
	private FluorescentTubeModel() {}
	static void render(int color)
	{
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glColor4f(.067f, .067f, .067f, 1);
		MODEL.renderOnly("ends");
		GL11.glColor4f(((color >> 16) & 255) / 255f * .3f, ((color >> 8) & 255) / 255f * .3f, (color & 255) / 255f * .3f, 1);
		MODEL.renderOnly("tube");
	}
}
