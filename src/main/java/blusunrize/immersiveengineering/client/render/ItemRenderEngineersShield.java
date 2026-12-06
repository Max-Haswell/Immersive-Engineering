/* Original shield model and texture by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.api.shader.IShaderItem;
import blusunrize.immersiveengineering.api.shader.ShaderCase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.model.obj.GroupObject;
import blusunrize.immersiveengineering.common.items.ItemEngineersShield;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class ItemRenderEngineersShield implements IItemRenderer
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/shield_render_legacy.obj");
	private static boolean isRaised(ItemStack stack, Object[] data)
	{
		if (stack == null || data == null || data.length <= 1 || !(data[1] instanceof EntityPlayer)) return false;
		EntityPlayer player = (EntityPlayer)data[1];
		ItemStack active = player.getItemInUse();
		// Forge or render optimizers may pass a copy of the active stack.
		return active != null && active.getItem() == stack.getItem() && player.getItemInUseCount() > 0;
	}
	@Override public boolean handleRenderType(ItemStack stack, ItemRenderType type) { return true; }
	@Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) { return true; }
	@Override public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		try
		{
		if (type == ItemRenderType.INVENTORY)
		{
			GL11.glRotatef(-90, 0, 1, 0);
			GL11.glScalef(.62f, .62f, .62f);
		}
		else if (type == ItemRenderType.ENTITY)
		{
			if (RenderItem.renderInFrame) GL11.glRotatef(90, 1, 0, 0);
			GL11.glScalef(.6f, .6f, .6f);
		}
		else if (type == ItemRenderType.EQUIPPED_FIRST_PERSON)
		{
			boolean blocking = isRaised(stack, data);
			if (blocking)
			{
				// Forge's equipped-block helper first shifts the model by half a block.
				// Pull the viewport towards the centre and turn its face towards the camera.
				GL11.glTranslatef(-.60f, 1.25f, -.40f);
				GL11.glRotatef(45, 0, 1, 0);
			}
			else
			{
				GL11.glTranslatef(.38f, .70f, .5f);
				GL11.glRotatef(60, 0, 1, 0);
			}
			GL11.glScalef(1.45f, 1.45f, 1.45f);
		}
		else
		{
			// Keep the existing third-person placement independent of the first-person view.
			GL11.glTranslatef(.5f, .55f, .5f);
			GL11.glRotatef(90, 0, 1, 0);
			if (isRaised(stack, data))
				GL11.glRotatef(-25, 0, 1, 0);
		}
		GL11.glColor4f(1, 1, 1, 1);
		ItemEngineersShield item = (ItemEngineersShield)stack.getItem();
		ItemStack shader = item.getShaderItem(stack);
		ShaderCase shaderCase = shader != null && shader.getItem() instanceof IShaderItem
				? ((IShaderItem)shader.getItem()).getShaderCase(shader, stack, item.getShaderType()) : null;
		if (shaderCase == null)
		{
			ClientUtils.bindTexture("immersiveengineering:textures/items/shield.png");
			MODEL.renderOnly("shield");
			if (item.getUpgrades(stack).getBoolean("flash")) MODEL.renderOnly("flash");
			if (item.getUpgrades(stack).getBoolean("shock")) MODEL.renderOnly("shock");
		}
		else
		{
			ClientUtils.bindAtlas(1);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(770, 771, 0, 1);
			for (GroupObject group : MODEL.groupObjects)
			{
				if (!("shield".equals(group.name) || ("flash".equals(group.name) && item.getUpgrades(stack).getBoolean("flash"))
						|| ("shock".equals(group.name) && item.getUpgrades(stack).getBoolean("shock")))) continue;
				for (int pass = 0; pass < shaderCase.getPasses(shader, stack, group.name); pass++)
				{
					IIcon icon = shaderCase.getReplacementIcon(shader, stack, group.name, pass);
					if (icon == null) continue;
					int[] colour = shaderCase.getRGBAColourModifier(shader, stack, group.name, pass);
					if (colour == null || colour.length < 4) colour = new int[]{255,255,255,255};
					shaderCase.modifyRender(shader, stack, group.name, pass, true, type == ItemRenderType.INVENTORY);
					ClientUtils.tes().startDrawing(group.glDrawingMode);
					ClientUtils.tes().setColorRGBA(colour[0], colour[1], colour[2], colour[3]);
					ClientUtils.tessellateWavefrontGroupObjectWithIconUVs(group, icon);
					ClientUtils.tes().draw();
					shaderCase.modifyRender(shader, stack, group.name, pass, false, type == ItemRenderType.INVENTORY);
				}
			}
		}
		// Render the window last, from the original translucent texture, including when
		// a shader is installed. Do not let the pane occlude later translucent faces.
		ClientUtils.bindTexture("immersiveengineering:textures/items/shield.png");
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 0, 1);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glAlphaFunc(GL11.GL_GREATER, .01f);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		MODEL.renderOnly("shield_glass");
		}
		finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
	}
}
