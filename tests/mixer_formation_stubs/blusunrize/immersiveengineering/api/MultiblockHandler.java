package blusunrize.immersiveengineering.api;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
public class MultiblockHandler {
 public interface IMultiblock { String getUniqueName();boolean isBlockTrigger(Block b,int meta);boolean createStructure(World w,int x,int y,int z,int side,EntityPlayer p);ItemStack[][][] getStructureManual();ItemStack[] getTotalMaterials();boolean overwriteBlockRender(ItemStack s,int i);float getManualScale();boolean canRenderFormedStructure();void renderFormedStructure(); }
}
