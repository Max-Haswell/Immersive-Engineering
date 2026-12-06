package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/** Rendering of the creative prototype, not the full two-block Tesla coil. */
public final class ItemRenderTeslaPrototype implements IItemRenderer
{
    @Override public boolean handleRenderType(ItemStack stack,ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper) { return true; }
    @Override public void renderItem(ItemRenderType type,ItemStack stack,Object... data)
    {
        GL11.glPushMatrix(); GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try
        {
            if(type==ItemRenderType.INVENTORY)
            {
                GL11.glRotatef(25,1,0,0); GL11.glRotatef(45,0,1,0);
                GL11.glScalef(.8f,.8f,.8f); GL11.glTranslatef(-.5f,-.5f,-.5f);
            }
            else if(type==ItemRenderType.ENTITY)
            {
                if(RenderItem.renderInFrame) GL11.glRotatef(90,1,0,0);
                GL11.glScalef(.65f,.65f,.65f); GL11.glTranslatef(-.5f,0,-.5f);
            }
            else { GL11.glScalef(.65f,.65f,.65f); GL11.glTranslatef(.25f,0,.25f); }
            TileRenderTeslaPrototype.renderModel();
        }
        finally { GL11.glPopAttrib(); GL11.glPopMatrix(); }
    }
}
