package blusunrize.immersiveengineering.client.render;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/** Display only: this item represents a technical part, not a preformed machine. */
public final class ItemRenderMultiblockPreview implements IItemRenderer
{
    private final boolean mixer;
    public ItemRenderMultiblockPreview(boolean mixer){this.mixer=mixer;}
    @Override public boolean handleRenderType(ItemStack stack,ItemRenderType type){return true;}
    @Override public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack stack,ItemRendererHelper helper){return true;}
    @Override public void renderItem(ItemRenderType type,ItemStack stack,Object... data)
    {
        GL11.glPushMatrix();GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try
        {
            if(type==ItemRenderType.INVENTORY)
            {
                GL11.glRotatef(25,1,0,0);GL11.glRotatef(45,0,1,0);
                GL11.glScalef(.27f,.27f,.27f);GL11.glTranslatef(-.5f,mixer?-.47f:-.09f,-.5f);
            }
            else if(type==ItemRenderType.ENTITY)
            {
                if(RenderItem.renderInFrame)GL11.glRotatef(90,1,0,0);
                GL11.glScalef(.22f,.22f,.22f);GL11.glTranslatef(-.5f,1f,-.5f);
            }
            else
            {
                GL11.glTranslatef(.35f,.30f,.35f);GL11.glScalef(.30f,.30f,.30f);
            }
            GL11.glColor4f(1,1,1,1);
            if(mixer)TileRenderMixer.renderModel(false);else TileRenderAutoWorkbench.renderModel(false);
        }
        finally{GL11.glPopAttrib();GL11.glPopMatrix();}
    }
}
