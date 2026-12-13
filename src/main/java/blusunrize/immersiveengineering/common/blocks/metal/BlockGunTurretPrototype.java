package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.util.Utils;
import blusunrize.immersiveengineering.common.util.Lib;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/** Experimental single-block turret; collision and connections retain a full-block footprint. */
public final class BlockGunTurretPrototype extends BlockContainer
{
    public BlockGunTurretPrototype()
    {
        super(Material.iron);setBlockName(ImmersiveEngineering.MODID+".gunTurretPrototype");
        setBlockTextureName("immersiveengineering:metal_multiblockTop");setHardness(3f);setResistance(15f);
    }
    @Override public TileEntity createNewTileEntity(World world,int meta)
    {TileEntityGunTurretPrototype tile=new TileEntityGunTurretPrototype();TwoBlockMasterFactoryCapture.created(world,tile);return tile;}
    @Override public int getRenderType(){return -1;}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    public boolean isSideSolid(net.minecraft.world.IBlockAccess world,int x,int y,int z,net.minecraftforge.common.util.ForgeDirection side)
    {return side!=null && side!=net.minecraftforge.common.util.ForgeDirection.UNKNOWN;}
    @Override public int getMobilityFlag(){return 2;}
    private boolean removalStateValid(World world,EntityPlayer player,int x,int y,int z,int metadata,
            TileEntity tile,ItemStack held,ItemStack snapshot,int slot,boolean creative)
    {
        return !player.isDead && player.capabilities.isCreativeMode==creative && slot>=0 && slot<9
                && player.worldObj==world && player.getDistanceSq(x+.5,y+.5,z+.5)<=64
                && player.inventory.currentItem==slot && player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot)
                && world.blockExists(x,y,z) && world.getBlock(x,y,z)==this && world.getBlockMetadata(x,y,z)==metadata
                && world.getTileEntity(x,y,z)==tile && !((TileEntityGunTurretPrototype)tile).hasTwoBlockMachineData() && ((TileEntityGunTurretPrototype)tile).isEmptyForRemoval();
    }
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {
        if(world!=null && !world.isRemote && world.blockExists(x,y,z))
        {
            TileEntity part=world.getTileEntity(x,y,z);
            if(part instanceof TileEntityGunTurretPrototype && ((TileEntityGunTurretPrototype)part).hasTwoBlockMachineData())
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
        if(!(tile instanceof TileEntityGunTurretPrototype) || ((TileEntityGunTurretPrototype)tile).hasTwoBlockMachineData() || !((TileEntityGunTurretPrototype)tile).isEmptyForRemoval()) return false;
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
            if(tile instanceof TileEntityGunTurretPrototype && !((TileEntityGunTurretPrototype)tile).hasTwoBlockMachineData() && ((TileEntityGunTurretPrototype)tile).isEmptyForRemoval()
                    && world.blockExists(x,y,z) && world.getBlock(x,y,z)==this && world.getTileEntity(x,y,z)==tile
                    && !((TileEntityGunTurretPrototype)tile).hasTwoBlockMachineData() && ((TileEntityGunTurretPrototype)tile).isEmptyForRemoval())super.onBlockExploded(world,x,y,z,explosion);
        }
        finally { PrototypeMachineOperationGuard.exit(); }
    }
    @Override public boolean onBlockActivated(World world,int x,int y,int z,EntityPlayer player,int side,float hx,float hy,float hz)
    {
        if(player==null)return false;
        ItemStack held=player.getHeldItem();boolean hammer=Utils.isHammer(held);
        if(!player.isSneaking())
        {
            boolean dust=held!=null && held.getItem()==Items.redstone;
            TileEntity tile=world.getTileEntity(x,y,z); if(!(tile instanceof TileEntityGunTurretPrototype))return false;
            if(!hammer && !dust)
            {
                if(held!=null)return false;
                if(!world.isRemote && ((TileEntityGunTurretPrototype)tile).canAccessGui(player))
                    player.openGui(ImmersiveEngineering.instance,Lib.GUIID_GunTurretPrototype,world,x,y,z);
                return true;
            }
            if(!world.isRemote)
            {
                TileEntityGunTurretPrototype turret=(TileEntityGunTurretPrototype)tile;
                String message=null;
                if(hammer && turret.toggleRange(player))message=turret.isShortRange()?"rangeShort":"rangeNormal";
                else if(!hammer && dust && turret.toggleRedstoneInverted(player))message=turret.isRedstoneInverted()?"redstoneInverted":"redstoneNormal";
                if(message!=null)player.addChatMessage(new ChatComponentTranslation("desc.ImmersiveEngineering.gunTurretPrototype."+message));
            }
            return true;
        }
        boolean redstone=held!=null && held.getItem()==Items.redstone;
        boolean ammo=TileEntityGunTurretPrototype.isSupportedAmmo(held);
        boolean rf=held!=null && held.getItem() instanceof cofh.api.energy.IEnergyContainerItem;
        if(!hammer && !redstone && !ammo && !rf && held!=null)return false;
        TileEntity tile=world.getTileEntity(x,y,z);if(!(tile instanceof TileEntityGunTurretPrototype))return false;
        if(!world.isRemote)
        {
            TileEntityGunTurretPrototype turret=(TileEntityGunTurretPrototype)tile;
            String message=null;
            if(hammer && turret.toggleExport(player))message=turret.isExport()?"export":"receive";
            else if(!hammer && redstone && turret.toggleEnabled(player))message=turret.isEnabled()?"enabled":"disabled";
            else if(!hammer && !redstone && (ammo || held==null) && turret.exchangeAmmo(player))message="ammoMoved";
            else if(!hammer && !redstone && !ammo && rf && turret.chargeHeldItem(player))message="charged";
            if(message!=null)player.addChatMessage(new ChatComponentTranslation("desc.ImmersiveEngineering.gunTurretPrototype."+message));
        }
        return true;
    }
}
