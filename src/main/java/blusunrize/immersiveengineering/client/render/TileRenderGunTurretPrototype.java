/* Original 1.12.2 gun turret geometry by BluSunrize, scaled for this prototype. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

/** Static display only: the prototype attacks in all directions and does not aim the model. */
public final class TileRenderGunTurretPrototype extends TileEntitySpecialRenderer
{
    private static final WavefrontObject MODEL=ClientUtils.getModel("immersiveengineering:models/gun_turret/gun_turret_prototype.obj");
    static void renderModel()
    {
        ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_device1_gun_turret.png");
        GL11.glColor4f(1,1,1,1);MODEL.renderOnly("turret");
    }
    @Override public void renderTileEntityAt(TileEntity tile,double x,double y,double z,float partial)
    {
        if(!(tile instanceof TileEntityGunTurretPrototype))return;
        GL11.glPushMatrix();GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try{GL11.glTranslated(x,y,z);renderModel();renderTrace((TileEntityGunTurretPrototype)tile);}
        finally{GL11.glPopAttrib();GL11.glPopMatrix();}
    }
    private static void renderTrace(TileEntityGunTurretPrototype turret)
    {
        if(turret.getClientTraceTicks()<=0)return;
        GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);GL11.glLineWidth(2f);GL11.glColor4f(1f,.8f,.3f,.85f);
        Tessellator tess=Tessellator.instance;tess.startDrawing(GL11.GL_LINES);
        tess.addVertex(.5,.5,.5);tess.addVertex(.5+turret.getClientTraceX(),.5+turret.getClientTraceY(),.5+turret.getClientTraceZ());tess.draw();
    }
}
