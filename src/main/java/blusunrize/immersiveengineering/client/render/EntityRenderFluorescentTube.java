package blusunrize.immersiveengineering.client.render;
import blusunrize.immersiveengineering.common.entities.EntityFluorescentTube;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class EntityRenderFluorescentTube extends Render
{
	public EntityRenderFluorescentTube() { shadowSize = 0; }
	@Override protected ResourceLocation getEntityTexture(Entity entity) { return null; }
	@Override public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks)
	{
		EntityFluorescentTube tube = (EntityFluorescentTube)entity;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		GL11.glTranslated(x, y+1, z);
		GL11.glRotatef(yaw+90, 0, 1, 0);
		GL11.glRotatef(tube.getTubeAngle(), 1, 0, 0);
		GL11.glScalef(1, 1.5f, 1);
		GL11.glTranslatef(-.5f, -.5f, -.5f);
		FluorescentTubeModel.render(tube.getColor(), tube.isTubeActive());
		GL11.glPopAttrib(); GL11.glPopMatrix();
	}
}
