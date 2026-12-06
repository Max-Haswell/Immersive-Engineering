/* Original model by Damien A.W. Hazard, adapted for the 1.7.10 prototype. */
package blusunrize.immersiveengineering.client.render;

import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityTeslaCoil;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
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
        GL11.glPushMatrix(); GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try { GL11.glTranslated(x,y,z); renderModel(); }
        finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
    }
}
