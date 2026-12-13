package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.block.Block;import net.minecraft.tileentity.TileEntity;import net.minecraft.world.World;
public class BlockTeslaCoil extends Block {public TileEntity createNewTileEntity(World w,int m){TileEntityTeslaCoil tile=new TileEntityTeslaCoil();TwoBlockMasterFactoryCapture.created(w,tile);return tile;}}
