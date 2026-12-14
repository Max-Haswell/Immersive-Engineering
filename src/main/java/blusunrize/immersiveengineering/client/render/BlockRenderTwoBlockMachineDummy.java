package blusunrize.immersiveengineering.client.render;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

/** Hide an intact auxiliary only when its machine master renders the model. */
public final class BlockRenderTwoBlockMachineDummy implements ISimpleBlockRenderingHandler
{
    public static final int RENDER_ID=RenderingRegistry.getNextAvailableRenderId();
    @Override public void renderInventoryBlock(Block block,int metadata,int modelId,RenderBlocks renderer) {}
    @Override public boolean shouldRender3DInInventory(int modelId){return false;}
    @Override public int getRenderId(){return RENDER_ID;}
    @Override public boolean renderWorldBlock(IBlockAccess access,int x,int y,int z,Block block,int modelId,RenderBlocks renderer)
    {
        TileEntity tile=access.getTileEntity(x,y,z);
        if(TeslaPairView.layout(tile)!=null || TurretPairView.layout(tile)!=null)return true;
        // Unknown, broken and unloaded links retain the visible warning cube.
        renderer.setRenderBounds(0,0,0,1,1,1);
        return renderer.renderStandardBlock(block,x,y,z);
    }
}
