/* Original 1.12.2 gun turret geometry by BluSunrize, scaled for this prototype. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.blocks.turret.TurretVisualAim;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;

/** Visual aim follows the tracked target or most recent shot, without changing server targeting. */
public final class TileRenderGunTurretPrototype extends TileEntitySpecialRenderer
{
    private static final WavefrontObject MODEL=ClientUtils.getModel("immersiveengineering:models/gun_turret/gun_turret_prototype.obj");
    private static final WavefrontObject FULL_MODEL=ClientUtils.getModel("immersiveengineering:models/gun_turret/gun_turret_fullsize.obj");
    static void renderFullModel()
    {
        ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_device1_gun_turret.png");
        GL11.glColor4f(1,1,1,1);FULL_MODEL.renderOnly("base", "gun", "action");
    }
    static void renderModel()
    {
        ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_device1_gun_turret.png");
        GL11.glColor4f(1,1,1,1);MODEL.renderOnly("base", "gun", "action");
    }
    @Override public void renderTileEntityAt(TileEntity tile,double x,double y,double z,float partial)
    {
        if(!(tile instanceof TileEntityGunTurretPrototype))return;
        GL11.glPushMatrix();GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try
        {
            GL11.glTranslated(x,y,z);
            TileEntityGunTurretPrototype turret=(TileEntityGunTurretPrototype)tile;
            ClientUtils.bindTexture("immersiveengineering:textures/blocks/metal_device1_gun_turret.png");
            if(turret.hasTwoBlockMachineData())
            {
                if(TurretPairView.layout(turret)!=null) renderLinked(turret,partial);
                else {GL11.glColor4f(1,1,1,1);FULL_MODEL.renderOnly("base");}
                return;
            }
            GL11.glColor4f(1,1,1,1);MODEL.renderOnly("base");
            GL11.glPushMatrix();
            try
            {
                GL11.glTranslatef(.51f, .48f, .68f);
                GL11.glRotatef(turret.getVisualYaw(partial),0,1,0);
                GL11.glRotatef(turret.getVisualPitch(partial),1,0,0);
                GL11.glTranslatef(-.51f,-.48f,-.68f);
                MODEL.renderOnly("gun");
                // The recoil is local to the rotating gun and scaled with the prototype mesh.
                GL11.glTranslatef(0,0,.15f*TurretVisualAim.recoil(turret.getClientRecoilTicks(),partial));
                MODEL.renderOnly("action");
            }
            finally{GL11.glPopMatrix();}
            renderTrace((TileEntityGunTurretPrototype)tile);
        }
        finally{GL11.glPopAttrib();GL11.glPopMatrix();}
    }
    /** Full-scale paired view. A blocked or unloaded pose hides moving geometry rather than clipping through blocks. */
    private static void renderLinked(TileEntityGunTurretPrototype turret,float partial)
    {
        GL11.glColor4f(1,1,1,1);FULL_MODEL.renderOnly("base");
        float yaw=turret.getVisualYaw(partial),pitch=turret.getVisualPitch(partial);
        if(!blusunrize.immersiveengineering.common.blocks.turret.TurretMotionWorldClearance.clearSweep(
                turret.getWorldObj(),turret.xCoord,turret.yCoord,turret.zCoord,
                turret.getVisualYaw(0),turret.getVisualPitch(0),yaw,pitch)
                || TurretPairView.layout(turret)==null)return;
        GL11.glPushMatrix();
        try
        {
            GL11.glTranslatef(.5f,1f,.5f);GL11.glRotatef(yaw,0,1,0);GL11.glRotatef(pitch,1,0,0);GL11.glTranslatef(-.5f,-1f,-.5f);
            FULL_MODEL.renderOnly("gun");
            GL11.glTranslatef(0,0,.3125f*TurretVisualAim.recoil(turret.getClientRecoilTicks(),partial));
            FULL_MODEL.renderOnly("action");
        }
        finally {GL11.glPopMatrix();}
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
