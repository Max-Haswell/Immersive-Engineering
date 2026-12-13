package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.world.BlockEvent;

/** Guarded player dismantling of an empty, fully linked pair. */
final class TwoBlockPlayerRemoval
{
    private TwoBlockPlayerRemoval() {}
    private static TileEntity partner(World world,TileEntity tile,TwoBlockMachineLink link)
    {
        Block master=link.isTurret()?IEContent.blockGunTurretPrototype:IEContent.blockTeslaCoilPrototype;
        Block dummy=IEContent.blockTwoBlockMachineDummy;
        if(master==null || dummy==null)return null;
        return TwoBlockMachineResolver.partner(world,link.isDummy()?dummy:master,link.isDummy()?master:dummy,tile);
    }
    /** Lets an intact auxiliary use the master's mining time; invalid links remain unbreakable. */
    static float hardness(World world,int x,int y,int z,EntityPlayer player)
    {
        if(world==null || player==null || !world.blockExists(x,y,z))return 0;
        try
        {
            TileEntity tile=world.getTileEntity(x,y,z);
            if(!(tile instanceof TileEntityTwoBlockMachineDummy))return 0;
            TwoBlockMachineLink link=((TileEntityTwoBlockMachineDummy)tile).getTwoBlockMachineLink();
            if(link==null || !link.isDummy() || partner(world,tile,link)==null)return 0;
            Block base=link.isTurret()?IEContent.blockGunTurretPrototype:IEContent.blockTeslaCoilPrototype;
            TwoBlockMachineLayout.Position p=link.partnerPosition();
            return base.getPlayerRelativeBlockHardness(player,world,p.x,p.y,p.z);
        }
        catch(RuntimeException failure){return 0;}
    }
    /** The clicked block already received its Forge break event in the normal player path. */
    static boolean remove(World world,EntityPlayer player,int x,int y,int z,boolean harvest)
    {
        if(world==null || world.isRemote || !(player instanceof EntityPlayerMP) || player.worldObj!=world || player.isDead
                || !world.blockExists(x,y,z))return false;
        try
        {
            TileEntity clicked=world.getTileEntity(x,y,z);
            if(!(clicked instanceof TwoBlockMachinePart))return false;
            TwoBlockMachineLink link=((TwoBlockMachinePart)clicked).getTwoBlockMachineLink();
            if(link==null)return false;
            TileEntity other=partner(world,clicked,link);
            TileEntity primary=link.isDummy()?other:clicked,secondary=link.isDummy()?clicked:other;
            if(!(primary instanceof TileEntityIEBase) || !(secondary instanceof TileEntityTwoBlockMachineDummy)
                    || (link.isTurret()?!(primary instanceof TileEntityGunTurretPrototype):!(primary instanceof TileEntityTeslaCoil)))return false;
            Block base=link.isTurret()?IEContent.blockGunTurretPrototype:IEContent.blockTeslaCoilPrototype;
            Ops ops=new Ops(world,(EntityPlayerMP)player,base,IEContent.blockTwoBlockMachineDummy,
                    (TileEntityIEBase)primary,(TileEntityTwoBlockMachineDummy)secondary,link,link.isDummy());
            boolean drop=link.isDummy() && harvest && !player.capabilities.isCreativeMode;
            return new TwoBlockRemovalTransaction().remove(ops,drop)==TwoBlockRemovalTransaction.Result.REMOVED;
        }
        catch(RuntimeException failure){return false;}
    }
    private static final class Ops implements TwoBlockRemovalTransaction.Operations
    {
        final World world;final EntityPlayerMP player;final Block base,dummy;
        final TileEntityIEBase master;final TileEntityTwoBlockMachineDummy part;final TwoBlockMachineLink link;
        final TwoBlockMachineLayout.Position[] pos;final int slot;final boolean creative,clickedDummy;
        final ItemStack held,snapshot;final NBTTagCompound masterData=new NBTTagCompound(),partData=new NBTTagCompound();
        boolean eventPosted;int mask;
        Ops(World world,EntityPlayerMP player,Block base,Block dummy,TileEntityIEBase master,TileEntityTwoBlockMachineDummy part,
            TwoBlockMachineLink link,boolean clickedDummy)
        {
            this.world=world;this.player=player;this.base=base;this.dummy=dummy;this.master=master;this.part=part;this.link=link;
            this.clickedDummy=clickedDummy;this.pos=new TwoBlockMachineLayout.Position[]{link.isDummy()?link.partnerPosition():link.position(),link.isDummy()?link.position():link.partnerPosition()};
            slot=player.inventory.currentItem;creative=player.capabilities.isCreativeMode;held=player.getHeldItem();snapshot=held==null?null:held.copy();
            master.writeCustomNBT(masterData,false);part.writeCustomNBT(partData,false);
        }
        private boolean empty(){return master instanceof TileEntityGunTurretPrototype?((TileEntityGunTurretPrototype)master).isEmptyForRemoval():((TileEntityTeslaCoil)master).isEmptyForRemoval();}
        private boolean cell(int i,boolean present)
        {
            TwoBlockMachineLayout.Position p=pos[i];
            if(p.y<0 || p.y>=world.getActualHeight() || !world.blockExists(p.x,p.y,p.z))return false;
            if(!present)return world.getBlock(p.x,p.y,p.z)==Blocks.air && world.getBlockMetadata(p.x,p.y,p.z)==0 && world.getTileEntity(p.x,p.y,p.z)==null;
            TileEntityIEBase expected=i==0?master:part;
            if(world.getBlock(p.x,p.y,p.z)!=(i==0?base:dummy) || world.getBlockMetadata(p.x,p.y,p.z)!=0
                    || world.getTileEntity(p.x,p.y,p.z)!=expected || expected.getWorldObj()!=world || expected.isInvalid()
                    || expected.xCoord!=p.x || expected.yCoord!=p.y || expected.zCoord!=p.z)return false;
            NBTTagCompound current=new NBTTagCompound();expected.writeCustomNBT(current,false);
            return current.equals(i==0?masterData:partData);
        }
        public boolean valid(int mask)
        {
            this.mask=mask;
            if((mask&~3)!=0 || world.isRemote || player.worldObj!=world || player.isDead || slot<0 || slot>=9
                    || player.inventory.currentItem!=slot || player.capabilities.isCreativeMode!=creative || player.getHeldItem()!=held
                    || !ItemStack.areItemStacksEqual(held,snapshot))return false;
            for(TwoBlockMachineLayout.Position p:pos)if(!(player.getDistanceSq(p.x+.5,p.y+.5,p.z+.5)<=64))return false;
            if(!cell(0,(mask&1)!=0) || !cell(1,(mask&2)!=0))return false;
            if((mask&1)!=0 && !empty())return false;
            return mask!=3 || TwoBlockMachineResolver.partner(world,base,dummy,master)==part;
        }
        public boolean permitted(int index)
        {
            int expected=mask;
            if(!eventPosted)
            {
                eventPosted=true;TwoBlockMachineLayout.Position p=pos[clickedDummy?0:1];
                BlockEvent.BreakEvent event=ForgeHooks.onBlockBreakEvent(world,player.theItemInWorldManager.getGameType(),player,p.x,p.y,p.z);
                if(event==null || event.isCanceled() || !valid(expected))return false;
            }
            TwoBlockMachineLayout.Position p=pos[index];
            if(!player.canPlayerEdit(p.x,p.y,p.z,1,held) || !valid(expected))return false;
            if(Protection.cantBreak(player,p.x,p.y,p.z) || !valid(expected))return false;
            if(Protection.cantInteract(player,held,p.x,p.y,p.z,1) || !valid(expected))return false;
            return player.canPlayerEdit(p.x,p.y,p.z,1,held) && valid(expected);
        }
        public boolean remove(int index)
        {
            if(!valid(mask))return false;TwoBlockMachineLayout.Position p=pos[index];
            return world.setBlock(p.x,p.y,p.z,Blocks.air,0,3) && cell(index,false);
        }
        public boolean drop()
        {
            if(!valid(0))return false;TwoBlockMachineLayout.Position p=pos[0];
            base.dropBlockAsItem(world,p.x,p.y,p.z,0,0);return true;
        }
    }
}
