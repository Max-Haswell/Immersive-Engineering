package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.common.IEContent;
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
    @Override public TileEntity createNewTileEntity(World world,int meta){return new TileEntityGunTurretPrototype();}
    @Override public int getRenderType(){return -1;}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    public boolean isSideSolid(net.minecraft.world.IBlockAccess world,int x,int y,int z,net.minecraftforge.common.util.ForgeDirection side)
    {return side!=null && side!=net.minecraftforge.common.util.ForgeDirection.UNKNOWN;}
    @Override public int getMobilityFlag(){return 2;}
    @Override public boolean removedByPlayer(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {
        if(world.isRemote)return super.removedByPlayer(world,player,x,y,z,harvest);
        TileEntity tile=world.getTileEntity(x,y,z);
        if(!(tile instanceof TileEntityGunTurretPrototype) || !((TileEntityGunTurretPrototype)tile).isEmptyForRemoval()
                || player==null || player.worldObj!=world || player.getDistanceSq(x+.5,y+.5,z+.5)>64
                || !player.canPlayerEdit(x,y,z,1,player.getHeldItem()) || Protection.cantBreak(player,x,y,z)
                || Protection.cantInteract(player,player.getHeldItem(),x,y,z,1))return false;
        return super.removedByPlayer(world,player,x,y,z,harvest);
    }
    @Override public void onBlockExploded(World world,int x,int y,int z,Explosion explosion)
    {
        TileEntity tile=world.getTileEntity(x,y,z);
        if(tile instanceof TileEntityGunTurretPrototype && ((TileEntityGunTurretPrototype)tile).isEmptyForRemoval())super.onBlockExploded(world,x,y,z,explosion);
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
        boolean ammo=held!=null && held.getItem()==IEContent.itemBullet && (held.getItemDamage()==2 || held.getItemDamage()==3 || held.getItemDamage()==4 || held.getItemDamage()==7 || held.getItemDamage()==8 || held.getItemDamage()==9);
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
