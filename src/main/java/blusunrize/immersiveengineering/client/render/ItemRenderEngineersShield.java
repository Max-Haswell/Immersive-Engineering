/* Original shield model and texture by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.items.ItemEngineersShield;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class ItemRenderEngineersShield implements IItemRenderer
{
	private static final WavefrontObject MODEL = ClientUtils.getModel("immersiveengineering:models/shield_legacy.obj");
	@Override public boolean handleRenderType(ItemStack stack, ItemRenderType type) { return true; }
	@Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) { return true; }
	@Override public void renderItem(ItemRenderType type, ItemStack stack, Object... data)
	{
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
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
		else
		{
			GL11.glTranslatef(.5f, .55f, .5f);
			GL11.glRotatef(90, 0, 1, 0);
			if (data.length > 1 && data[1] instanceof EntityPlayer && ((EntityPlayer)data[1]).getItemInUseCount() > 0)
				GL11.glRotatef(-25, 0, 1, 0);
			GL11.glScalef(.8f, .8f, .8f);
		}
		GL11.glColor4f(1, 1, 1, 1);
		ClientUtils.bindTexture("immersiveengineering:textures/items/shield.png");
		MODEL.renderOnly("shield");
		if (stack.getItem() instanceof ItemEngineersShield)
		{
			ItemEngineersShield item = (ItemEngineersShield)stack.getItem();
			if (item.getUpgrades(stack).getBoolean("flash")) MODEL.renderOnly("flash");
			if (item.getUpgrades(stack).getBoolean("shock")) MODEL.renderOnly("shock");
		}
		GL11.glPopAttrib(); GL11.glPopMatrix();
	}
}
