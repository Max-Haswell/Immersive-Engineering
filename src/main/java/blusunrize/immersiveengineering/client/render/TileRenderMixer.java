/* Original mixer and agitator geometry by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import java.util.List;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.FluidStack;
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
	/** Each fluid surface uses its stack-specific sprite and tint; no world writes occur. */
	private static void renderFluids(TileEntityMixer mixer)
	{
		List<FluidStack> fluids=mixer.getFluidLayers();
		int[] amounts=new int[fluids.size()];
		for (int i=0;i<amounts.length;i++) amounts[i]=fluids.get(i)==null ? 0 : fluids.get(i).amount;
		List<MixerFluidSurface.Layer> layers=MixerFluidSurface.layout(amounts,8000);
		if (layers.isEmpty()) return;
		ClientUtils.bindAtlas(0);
		GL11.glEnable(GL11.GL_BLEND); GL11.glDisable(GL11.GL_CULL_FACE); GL11.glDisable(GL11.GL_LIGHTING);
		OpenGlHelper.glBlendFunc(770,771,1,0);
		GL11.glDepthMask(false);
		Tessellator tess=Tessellator.instance;
		for (MixerFluidSurface.Layer layer : layers)
		{
			FluidStack fluid=fluids.get(layer.index);
			if (fluid==null || fluid.getFluid()==null) continue;
			IIcon icon=fluid.getFluid().getIcon(fluid);
			if (icon==null) continue;
			int color=fluid.getFluid().getColor(fluid);
			tess.startDrawingQuads();
			tess.setBrightness(mixer.getWorldObj().getLightBrightnessForSkyBlocks(mixer.xCoord,mixer.yCoord,mixer.zCoord,0));
			tess.setColorRGBA_F((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,1f);
			drawSurface(tess,icon,layer.y,layer.halfWidth);
			tess.draw();
		}
	}
	/** Tile the icon in one-block squares rather than stretching it across the vessel. */
	private static void drawSurface(Tessellator tess,IIcon icon,double y,double half)
	{
		double min=.5-half,max=.5+half;
		for (double x=min;x<max;x+=1) for (double z=min;z<max;z+=1)
		{
			double x1=Math.min(max,x+1),z1=Math.min(max,z+1);
			double u0=icon.getMinU(),v0=icon.getMinV();
			double u1=u0+(icon.getMaxU()-u0)*(x1-x),v1=v0+(icon.getMaxV()-v0)*(z1-z);
			tess.addVertexWithUV(x,y,z,u0,v0); tess.addVertexWithUV(x,y,z1,u0,v1);
			tess.addVertexWithUV(x1,y,z1,u1,v1); tess.addVertexWithUV(x1,y,z,u1,v0);
		}
	}

	@Override public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
	{
		if (!(tile instanceof TileEntityMixer)) return;
		TileEntityMixer mixer = (TileEntityMixer)tile;
		if (mixer.formed && mixer.pos != TileEntityMixer.MASTER) return;
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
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
			if (mixer.formed) renderFluids(mixer);
		}
		finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
	}
}
