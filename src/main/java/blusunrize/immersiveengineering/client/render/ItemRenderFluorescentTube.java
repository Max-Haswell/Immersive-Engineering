package blusunrize.immersiveengineering.client.render;
import blusunrize.immersiveengineering.common.items.ItemFluorescentTube;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public final class ItemRenderFluorescentTube implements IItemRenderer
{
	@Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
	@Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }
	@Override public void renderItem(ItemRenderType type, ItemStack item, Object... data)
	{
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		if (type == ItemRenderType.INVENTORY)
		{
			GL11.glRotatef(-42, 0, 0, 1);
			GL11.glScalef(1.25f, 1.25f, 1.25f);
			GL11.glTranslatef(-.5f, -.5f, -.5f);
		}
		else if (type == ItemRenderType.ENTITY)
		{
			if (RenderItem.renderInFrame) GL11.glRotatef(90, 1, 0, 0);
			GL11.glScalef(.6f, .6f, .6f);
			GL11.glTranslatef(-.5f, 0, -.5f);
		}
		else
		{
			GL11.glTranslatef(.5f, .3f, .5f);
			GL11.glRotatef(-30, 1, 0, 0);
			GL11.glTranslatef(-.5f, 0, -.5f);
		}
		FluorescentTubeModel.render(ItemFluorescentTube.getColor(item));
		GL11.glPopAttrib(); GL11.glPopMatrix();
	}
}
