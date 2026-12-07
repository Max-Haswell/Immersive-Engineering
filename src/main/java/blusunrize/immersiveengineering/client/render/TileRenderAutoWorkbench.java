/* Auto-workbench geometry and textures by BluSunrize, adapted to Forge 1.7.10. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchVisualState;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

/** Partial animated 1.7.10 model; displays one representative item, not the upstream queue. */
public final class TileRenderAutoWorkbench extends TileEntitySpecialRenderer
{
	private static final WavefrontObject NORMAL=ClientUtils.getModel("immersiveengineering:models/auto_workbench/auto_workbench_legacy.obj");
	private static final WavefrontObject MIRRORED=ClientUtils.getModel("immersiveengineering:models/auto_workbench/auto_workbench_mirrored_legacy.obj");
	private static final WavefrontObject ANIMATED=ClientUtils.getModel("immersiveengineering:models/auto_workbench/auto_workbench_animated_legacy.obj");
	static void renderModel(boolean mirrored) { renderModel(mirrored,0,false); }
	static void renderModel(boolean mirrored,float frame,boolean blueprint)
	{
		WavefrontObject model=mirrored ? MIRRORED : NORMAL;
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_autoworkbench.png"); model.renderOnly("workbench_triangles","workbench_quads");
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_assembler.png"); model.renderOnly("assembler_triangles","assembler_quads");
		ClientUtils.bindTexture("immersiveengineering:textures/blocks/auto_workbench_conveyor_static.png"); model.renderOnly("conveyor_triangles","conveyor_quads");
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT);
		GL11.glPushMatrix();
		try
		{
			// Static mirrored model reflects the local X axis around x=0.5.
			if (mirrored) { GL11.glTranslated(1,0,0); GL11.glScaled(-1,1,1); GL11.glDisable(GL11.GL_CULL_FACE); }
			ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_autoworkbench.png");
			GL11.glPushMatrix();
			try { GL11.glTranslatef(0,AutoWorkbenchVisualState.lift(frame),0); ANIMATED.renderOnly("lift_quads"); }
			finally { GL11.glPopMatrix(); }
			GL11.glPushMatrix();
			try { GL11.glTranslated(.5,0,.5); GL11.glRotatef(AutoWorkbenchVisualState.drill(frame),0,1,0); GL11.glTranslated(-.5,0,-.5); ANIMATED.renderOnly("drill_quads"); }
			finally { GL11.glPopMatrix(); }
			float press=AutoWorkbenchVisualState.press(frame);
			GL11.glPushMatrix();
			try { GL11.glTranslated(1.5,1.375,.5); GL11.glRotatef(press*90,1,0,0); GL11.glTranslated(-1.5,-1.375,-.5); ANIMATED.renderOnly("press_quads"); }
			finally { GL11.glPopMatrix(); }
			GL11.glPushMatrix();
			try { GL11.glTranslatef(0,press*.0625f,0); ANIMATED.renderOnly("pressLift_quads"); }
			finally { GL11.glPopMatrix(); }
			if (blueprint) { ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_multiblock_autoworkbench_blueprint.png"); ANIMATED.renderOnly("blueprint_quads"); }
		}
		finally { GL11.glPopMatrix(); GL11.glPopAttrib(); }
	}
	/** Client-only visual copies, one per used input slot; never spawned into the world. */
	private static void renderItem(TileEntityAutoWorkbench workbench,float frame)
	{
		ItemStack[] items=workbench.getVisualItems();
		if(workbench.getWorldObj()==null || items.length==0) return;
		for(int i=0;i<items.length;i++)
		{
			float[] p=AutoWorkbenchItemPath.position(frame,workbench.mirrored);
			ItemStack item=items[i];
			if(p==null || item==null || item.getItem()==null) continue;
			// Compact grid, mirrored with the machine. Single-item layout is unchanged.
			if(items.length>1) { float dx=((i%4)-1.5f)*.105f; p[0]+=workbench.mirrored ? -dx : dx; p[2]+=(i/4)*.105f; }
			boolean previous=RenderItem.renderInFrame;
			GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_COLOR_BUFFER_BIT);
			GL11.glPushMatrix();
			try
			{
				item.stackSize=1;
				EntityItem display=new EntityItem(workbench.getWorldObj(),0,0,0,item); display.hoverStart=0;
				GL11.glTranslatef(p[0],p[1],p[2]); GL11.glRotatef(p[3],1,0,0); GL11.glScalef(items.length==1 ? .3125f : .14f,items.length==1 ? .3125f : .14f,items.length==1 ? .3125f : .14f);
				RenderItem.renderInFrame=true;
				RenderManager.instance.renderEntityWithPosYaw(display,0,0,0,0,0);
			}
			catch (RuntimeException failedItemRenderer) { /* Isolate failures in a single display item. */ }
			finally { RenderItem.renderInFrame=previous; GL11.glPopMatrix(); GL11.glPopAttrib(); }
		}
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
			GL11.glColor4f(1,1,1,1); renderModel(workbench.formed && workbench.mirrored,
					workbench.formed ? workbench.getVisualFrame(partialTicks) : 0, workbench.formed && workbench.getStackInSlot(0)!=null);
			if (workbench.formed) renderItem(workbench,workbench.getVisualFrame(partialTicks));
		}
		finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
	}
}
