/* Auto-workbench geometry and textures by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

/** Static preview of the complete multiblock; moving parts are not animated yet. */
public final class TileRenderAutoWorkbench extends TileEntitySpecialRenderer
{
	private static final WavefrontObject NORMAL=ClientUtils.getModel("immersiveengineering:models/auto_workbench/auto_workbench_legacy.obj");
	private static final WavefrontObject MIRRORED=ClientUtils.getModel("immersiveengineering:models/auto_workbench/auto_workbench_mirrored_legacy.obj");
	static void renderModel(boolean mirrored)
	{
		WavefrontObject model=mirrored ? MIRRORED : NORMAL;
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_autoworkbench.png"); model.renderOnly("workbench_triangles","workbench_quads");
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_assembler.png"); model.renderOnly("assembler_triangles","assembler_quads");
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/auto_workbench_conveyor_static.png"); model.renderOnly("conveyor_triangles","conveyor_quads");
	}
	@Override public void renderTileEntityAt(TileEntity tile,double x,double y,double z,float partialTicks)
	{
		if(!(tile instanceof TileEntityAutoWorkbench)) return;
		TileEntityAutoWorkbench workbench=(TileEntityAutoWorkbench)tile;
		if(workbench.formed && workbench.pos!=TileEntityAutoWorkbench.MASTER) return;
		GL11.glPushMatrix(); GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
		try
		{
			if(!workbench.formed)
			{
				// Visible diagnostic miniature for old /give parts, not a working machine.
				GL11.glTranslated(x+.35,y+.30,z+.35); GL11.glScalef(.30f,.30f,.30f);
			}
			else
			{
				GL11.glTranslated(x+.5,y,z+.5);
				GL11.glRotatef(workbench.facing==3 ? 180 : workbench.facing==4 ? 90 : workbench.facing==5 ? -90 : 0,0,1,0);
				GL11.glTranslated(-.5,0,-.5);
			}
			GL11.glColor4f(1,1,1,1); renderModel(workbench.formed && workbench.mirrored);
		}
		finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
	}
}
