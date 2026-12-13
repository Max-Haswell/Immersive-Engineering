package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Utils;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/** Tesla prototype: new placements use a linked pair; legacy single-block saves remain supported. */
public final class BlockTeslaCoil extends BlockContainer
{
	public BlockTeslaCoil()
	{
		super(Material.iron); setBlockName(ImmersiveEngineering.MODID+".teslaCoilPrototype");
		setBlockTextureName("immersiveengineering:metal_device1_teslacoil"); setHardness(3f); setResistance(15f);
	}
	@Override public TileEntity createNewTileEntity(World world,int meta)
    {TileEntityTeslaCoil tile=new TileEntityTeslaCoil();TwoBlockMasterFactoryCapture.created(world,tile);return tile;}
	@Override public int getRenderType() { return -1; }
	@Override public boolean isOpaqueCube() { return false; }
	@Override public boolean renderAsNormalBlock() { return false; }
	/** The original full-block prototype supported connectors on every face. */
	public boolean isSideSolid(net.minecraft.world.IBlockAccess world,int x,int y,int z,net.minecraftforge.common.util.ForgeDirection side)
	{ return side!=null && side!=net.minecraftforge.common.util.ForgeDirection.UNKNOWN; }
	@Override public int getMobilityFlag() { return 2; }
    private boolean removalStateValid(World world,EntityPlayer player,int x,int y,int z,int metadata,
            TileEntity tile,ItemStack held,ItemStack snapshot,int slot,boolean creative)
    {
        return !player.isDead && player.capabilities.isCreativeMode==creative && slot>=0 && slot<9
                && player.worldObj==world && player.getDistanceSq(x+.5,y+.5,z+.5)<=64
                && player.inventory.currentItem==slot && player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
                && world.blockExists(x,y,z) && world.getBlock(x,y,z)==this && world.getBlockMetadata(x,y,z)==metadata
                && world.getTileEntity(x,y,z)==tile && !((TileEntityTeslaCoil)tile).hasTwoBlockMachineData() && ((TileEntityTeslaCoil)tile).isEmptyForRemoval();
    }
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {
        if(world!=null && !world.isRemote && world.blockExists(x,y,z))
        {
            TileEntity part=world.getTileEntity(x,y,z);
            if(part instanceof TileEntityTeslaCoil && ((TileEntityTeslaCoil)part).hasTwoBlockMachineData())
                return TwoBlockPlayerRemoval.remove(world,player,x,y,z,harvest);
        }
        if(!PrototypeMachineOperationGuard.enter())return false;
        try { return removeGuarded(world,player,x,y,z,harvest); }
        finally { PrototypeMachineOperationGuard.exit(); }
    }
    private boolean removeGuarded(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {
        if(world.isRemote) return super.removedByPlayer(world,player,x,y,z,harvest);
        if(player==null || player.isDead || player.worldObj!=world || !world.blockExists(x,y,z) || world.getBlock(x,y,z)!=this
                || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64)) return false;
        TileEntity tile=world.getTileEntity(x,y,z);
        if(!(tile instanceof TileEntityTeslaCoil) || ((TileEntityTeslaCoil)tile).hasTwoBlockMachineData() || !((TileEntityTeslaCoil)tile).isEmptyForRemoval()) return false;
        int metadata=world.getBlockMetadata(x,y,z), slot=player.inventory.currentItem; boolean creative=player.capabilities.isCreativeMode;
        if(slot<0 || slot>=9)return false;
        ItemStack held=player.getHeldItem(), snapshot=held==null?null:held.copy();
        try
        {
            if(!player.canPlayerEdit(x,y,z,1,held) || !removalStateValid(world,player,x,y,z,metadata,tile,held,snapshot,slot,creative))return false;
            if(Protection.cantBreak(player,x,y,z) || !removalStateValid(world,player,x,y,z,metadata,tile,held,snapshot,slot,creative))return false;
            if(Protection.cantInteract(player,held,x,y,z,1) || !removalStateValid(world,player,x,y,z,metadata,tile,held,snapshot,slot,creative))return false;
            if(!player.canPlayerEdit(x,y,z,1,held) || !removalStateValid(world,player,x,y,z,metadata,tile,held,snapshot,slot,creative))return false;
        }
        catch(RuntimeException failure) { return false; }
        return super.removedByPlayer(world,player,x,y,z,harvest);
    }
	@Override public void onBlockExploded(World world,int x,int y,int z,Explosion explosion)
	{
        if(!PrototypeMachineOperationGuard.enter())return;
        try
        {
            if(world==null || !world.blockExists(x,y,z) || world.getBlock(x,y,z)!=this)return;
            TileEntity tile=world.getTileEntity(x,y,z);
            if(tile instanceof TileEntityTeslaCoil && !((TileEntityTeslaCoil)tile).hasTwoBlockMachineData() && ((TileEntityTeslaCoil)tile).isEmptyForRemoval()
                    && world.blockExists(x,y,z) && world.getBlock(x,y,z)==this && world.getTileEntity(x,y,z)==tile
                    && !((TileEntityTeslaCoil)tile).hasTwoBlockMachineData() && ((TileEntityTeslaCoil)tile).isEmptyForRemoval())super.onBlockExploded(world,x,y,z,explosion);
        }
        finally { PrototypeMachineOperationGuard.exit(); }
	}
	@Override public boolean onBlockActivated(World world,int x,int y,int z,EntityPlayer player,int side,float hx,float hy,float hz)
	{
		if(player==null) return false;
		boolean hammer=Utils.isHammer(player.getHeldItem()), sneak=player.isSneaking();
		boolean rfItem=player.getHeldItem()!=null && player.getHeldItem().getItem() instanceof cofh.api.energy.IEnergyContainerItem;
		boolean redstone=player.getHeldItem()!=null && player.getHeldItem().getItem()==net.minecraft.init.Items.redstone;
		if(!(hammer || (sneak && (rfItem || redstone || player.getHeldItem()==null)))) return false;
		TileEntity tile=world.getTileEntity(x,y,z); if(!(tile instanceof TileEntityTeslaCoil)) return false;
		if(!world.isRemote)
		{
			TileEntityTeslaCoil coil=(TileEntityTeslaCoil)tile;
			String message=null;
			if(hammer && sneak && coil.toggleEnergyExport(player)) message=coil.isEnergyExport()?"export":"receive";
			else if(hammer && !sneak && coil.toggleRedstoneInverted(player)) message=coil.isRedstoneInverted()?"redstoneInverted":"redstoneNormal";
			else if(!hammer && sneak && redstone && coil.toggleHostileMode(player)) message=coil.isHostileMode()?"hostileOn":"hostileOff";
			else if(!hammer && sneak && rfItem && coil.chargeHeldItem(player)) message="charged";
			else if(!hammer && sneak && player.getHeldItem()==null && coil.toggleLowPower(player)) message=coil.isLowPower()?"lowPower":"highPower";
			if(message!=null) player.addChatMessage(new net.minecraft.util.ChatComponentTranslation("desc.ImmersiveEngineering.teslaPrototype."+message));
		}
		return true;
	}
}
