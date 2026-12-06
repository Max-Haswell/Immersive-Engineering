/* Original model by Damien A.W. Hazard, adapted for the 1.7.10 prototype. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

public final class TileRenderTeslaPrototype extends TileEntitySpecialRenderer
{
    private static final WavefrontObject MODEL=ClientUtils.getModel("immersiveengineering:models/tesla_coil/teslacoil_prototype.obj");
    static void renderModel()
    {
        ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_device1_teslacoil.png");
        GL11.glColor4f(1,1,1,1);
        MODEL.renderOnly("coil");
    }
    @Override public void renderTileEntityAt(TileEntity tile,double x,double y,double z,float partial)
    {
        if(!(tile instanceof TileEntityTeslaCoil)) return;
        GL11.glPushMatrix(); GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try { GL11.glTranslated(x,y,z); renderModel(); renderArc((TileEntityTeslaCoil)tile); }
        finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
    }
    private static void renderArc(TileEntityTeslaCoil tile)
    {
        if (tile.getClientArcTicks()<=0) return;
        double[][] points=TeslaArcGeometry.points(tile.getClientArcX(),tile.getClientArcY(),tile.getClientArcZ(),tile.getClientArcSequence());
        if (points.length==0) return;
        GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND); GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        drawArc(points,3f,.15f,.55f,1f,.45f);
        drawArc(points,1f,.85f,.95f,1f,.95f);
    }
    private static void drawArc(double[][] points,float width,float r,float g,float b,float alpha)
    {
        GL11.glLineWidth(width); GL11.glColor4f(r,g,b,alpha);
        Tessellator tess=Tessellator.instance; tess.startDrawing(GL11.GL_LINE_STRIP);
        for (double[] p:points) tess.addVertex(p[0],p[1],p[2]);
        tess.draw();
    }
}
