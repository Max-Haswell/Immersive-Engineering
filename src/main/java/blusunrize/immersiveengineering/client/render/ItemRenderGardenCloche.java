/* Original belljar model by BluSunrize; adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

/** Item rendering only: placed legacy cloches remain single-block machines. */
public final class ItemRenderGardenCloche implements IItemRenderer
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/belljar_legacy.obj");
	private static final String BELL = "immersiveengineering:textures/models/belljar.png";
	private static final String WOOD = "immersiveengineering:textures/models/belljar_wood.png";

	@Override public boolean handleRenderType(ItemStack stack, ItemRenderType type) { return true; }
	@Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) { return true; }

	@Override public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		if (type == ItemRenderType.INVENTORY)
		{
			GL11.glRotatef(25, 1, 0, 0);
			GL11.glRotatef(45, 0, 1, 0);
			GL11.glScalef(.48f, .48f, .48f);
			GL11.glTranslatef(-.5f, -1.5f, -.5f);
		}
		else if (type == ItemRenderType.ENTITY)
		{
			if (RenderItem.renderInFrame) GL11.glRotatef(90, 1, 0, 0);
			GL11.glScalef(.32f, .32f, .32f);
			GL11.glTranslatef(-.5f, 0, -.5f);
		}
		else
		{
			GL11.glScalef(.4f, .4f, .4f);
			GL11.glTranslatef(.75f, 0, .75f);
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 0, 1);
		ClientUtils.bindTexture(BELL);
		MODEL.renderOnly("base_a", "base_b");
		ClientUtils.bindTexture(WOOD);
		MODEL.renderOnly("farmland");
		ClientUtils.bindTexture(BELL);
		GL11.glDisable(GL11.GL_CULL_FACE);
		MODEL.renderOnly("glass");
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
}
