package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.block.Block;import net.minecraft.tileentity.TileEntity;import net.minecraft.world.World;
public class BlockGunTurretPrototype extends Block {public TileEntity createNewTileEntity(World w,int m){TileEntityGunTurretPrototype tile=new TileEntityGunTurretPrototype();TwoBlockMasterFactoryCapture.created(w,tile);return tile;}}
