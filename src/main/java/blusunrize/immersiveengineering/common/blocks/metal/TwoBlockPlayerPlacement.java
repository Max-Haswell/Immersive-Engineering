package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.UUID;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Internal intermediate adapter, NOT an ItemBlock implementation. READY leaves an
 * unowned pair in the world and does not debit an item or post Forge placement
 * events. It must not be called by gameplay until those responsibilities and
 * two-part removal are implemented. All results are snapshots, not reservations.
 */
final class TwoBlockPlayerPlacement
{
    enum Result { REJECTED, READY, UNCERTAIN }
    enum AbortResult { ABORTED, UNCERTAIN }
    enum CommitResult { OWNED, ABORTED, UNCERTAIN }
    /** A single guarded foreign callback, for example a Forge multi-place event. */
    interface PlacementEvent { boolean allowed(); }
    static final class Attempt
    {
        final Result result;private final Operations operations;private boolean closed;
        private Attempt(Result result,Operations operations){this.result=result;this.operations=operations;}
        /** One-shot ownership transition; this does not consume the item. */
        CommitResult commitOwner()
        {
            if(result!=Result.READY || closed || !TwoBlockTransactionGuard.enter())return CommitResult.UNCERTAIN;
            closed=true;
            try
            {
                if(!operations.authorized(3) || !operations.pairCurrent())
                    return operations.cleanUnowned()?CommitResult.ABORTED:CommitResult.UNCERTAIN;
                return operations.assignOwner()?CommitResult.OWNED:CommitResult.UNCERTAIN;
            }
            catch(RuntimeException failure){return CommitResult.UNCERTAIN;}
            finally {TwoBlockTransactionGuard.exit();}
        }
        /** Explicit one-shot, re-authorized cleanup of an unchanged unowned pair. */
        AbortResult abort()
        {
            if(result!=Result.READY || closed || !TwoBlockTransactionGuard.enter())return AbortResult.UNCERTAIN;
            closed=true;
            try
            {
                if(!operations.authorized(3) || !operations.rollback(1))return AbortResult.UNCERTAIN;
                if(!operations.authorized(1) || !operations.rollback(0))return AbortResult.UNCERTAIN;
                return operations.valid(0)?AbortResult.ABORTED:AbortResult.UNCERTAIN;
            }
            catch(RuntimeException failure){return AbortResult.UNCERTAIN;}
            finally {TwoBlockTransactionGuard.exit();}
        }
    }
    private TwoBlockPlayerPlacement() {}
    private static Attempt rejected(){return new Attempt(Result.REJECTED,null);}
    static Attempt begin(World world,EntityPlayer player,ItemStack stack,TwoBlockMachineLayout requested,
                         Block master,BlockTwoBlockMachineDummy dummy,int side)
    {return begin(world,player,stack,requested,master,dummy,side,null);}
    static Attempt begin(World world,EntityPlayer player,ItemStack stack,TwoBlockMachineLayout requested,
                         Block master,BlockTwoBlockMachineDummy dummy,int side,PlacementEvent event)
    {
        if(world==null || player==null || stack==null || requested==null || master==null || dummy==null || side<0 || side>=6)return rejected();
        boolean transactionStarted=false;
        try
        {
            boolean turret=master instanceof BlockGunTurretPrototype;
            if(!turret && !(master instanceof BlockTeslaCoil))return rejected();
            if(world.isRemote || player.isDead || player.worldObj!=world || player.getHeldItem()!=stack
                    || stack.stackSize<=0 || stack.getItem()!=Item.getItemFromBlock(master))return rejected();
            int originalSlot=player.inventory.currentItem;boolean originalCreative=player.capabilities.isCreativeMode;
            ItemStack originalStack=stack.copy();
            if(originalSlot<0 || originalSlot>=9 || !ItemStack.areItemStacksEqual(stack,originalStack))return rejected();
            TwoBlockMachineLayout.Position base=requested.base(),requestedDummy=requested.dummy();
            TwoBlockMachineLayout normalized=turret?TwoBlockMachineLayout.turret(base.x,base.y,base.z,requested.facing(),world.getActualHeight())
                    :TwoBlockMachineLayout.tesla(base.x,base.y,base.z,requested.facing(),world.getActualHeight());
            if(normalized==null)return rejected();
            TwoBlockMachineLayout.Position actualDummy=normalized.dummy();
            if(actualDummy.x!=requestedDummy.x || actualDummy.y!=requestedDummy.y || actualDummy.z!=requestedDummy.z)return rejected();
            if(!TwoBlockPlacementPreflight.canPlace(world,player,stack,normalized,side))return rejected();
            UUID id=UUID.randomUUID();
            TwoBlockMachineLink a=TwoBlockMachineLink.create(id,turret,false,normalized.facing(),base.x,base.y,base.z,world.getActualHeight());
            TwoBlockMachineLink b=TwoBlockMachineLink.create(id,turret,true,normalized.facing(),base.x,base.y,base.z,world.getActualHeight());
            if(a==null || b==null)return rejected();
            Operations ops=new Operations(world,player,stack,originalStack,normalized,master,dummy,a,b,side,originalSlot,originalCreative,event);
            transactionStarted=true;
            TwoBlockPlacementTransaction.Result result=new TwoBlockPlacementTransaction().place(ops);
            if(result==TwoBlockPlacementTransaction.Result.PLACED)return new Attempt(Result.READY,ops);
            return new Attempt(result==TwoBlockPlacementTransaction.Result.REJECTED?Result.REJECTED:Result.UNCERTAIN,null);
        }
        catch(RuntimeException failure){return transactionStarted?new Attempt(Result.UNCERTAIN,null):rejected();}
    }
    private static final class Operations implements TwoBlockPlacementTransaction.Operations
    {
        final World world;final EntityPlayer player;final ItemStack stack,snapshot;final int slot,side;final boolean creative;
        final TwoBlockMachineLayout layout;final Block master;final BlockTwoBlockMachineDummy dummy;final TwoBlockMachineLink a,b;
        TwoBlockMasterWorldWrite.Receipt masterReceipt;TwoBlockDummyWorldWrite.Receipt dummyReceipt;
        boolean uncertainMaster,uncertainDummy;int currentMask;final PlacementEvent event;
        Operations(World world,EntityPlayer player,ItemStack stack,ItemStack snapshot,TwoBlockMachineLayout layout,
                   Block master,BlockTwoBlockMachineDummy dummy,TwoBlockMachineLink a,TwoBlockMachineLink b,int side,int slot,boolean creative,PlacementEvent event)
        {
            this.world=world;this.player=player;this.stack=stack;this.snapshot=snapshot;this.layout=layout;
            this.master=master;this.dummy=dummy;this.a=a;this.b=b;this.side=side;
            this.slot=slot;this.creative=creative;this.event=event;
        }
        private boolean air(TwoBlockMachineLayout.Position p)
        {return world.blockExists(p.x,p.y,p.z) && world.getBlock(p.x,p.y,p.z)==Blocks.air && world.getBlockMetadata(p.x,p.y,p.z)==0 && world.getTileEntity(p.x,p.y,p.z)==null;}
        private boolean actorState()
        {
            if(world.isRemote || player.worldObj!=world || player.isDead || player.capabilities.isCreativeMode!=creative
                    || slot<0 || slot>=9 || player.inventory.currentItem!=slot || player.getHeldItem()!=stack
                    || stack.stackSize<=0 || !ItemStack.areItemStacksEqual(stack,snapshot)
                    || stack.getItem()!=Item.getItemFromBlock(master))return false;
            int height=world.getActualHeight();TwoBlockMachineLayout.Position[] parts={layout.base(),layout.dummy()};
            for(TwoBlockMachineLayout.Position p:parts)
                if(p.y<0 || p.y>=height || !world.blockExists(p.x,p.y,p.z) || !(player.getDistanceSq(p.x+.5,p.y+.5,p.z+.5)<=64))return false;
            return true;
        }
        private boolean state(int mask)
        {
            if((mask&~3)!=0 || !actorState())return false;
            return ((mask&1)==0?air(layout.base()):masterReceipt!=null && masterReceipt.isCurrent())
                    && ((mask&2)==0?air(layout.dummy()):dummyReceipt!=null && dummyReceipt.isCurrent());
        }
        /** Never overwrite or remove even our own write after access was revoked. */
        private boolean rollbackAuthorized()
        {
            if(!actorState())return false;
            TwoBlockMachineLayout.Position[] parts={layout.base(),layout.dummy()};
            for(TwoBlockMachineLayout.Position p:parts)
            {
                if(!player.canPlayerEdit(p.x,p.y,p.z,side,stack) || !actorState())return false;
                if(Protection.cantBreak(player,p.x,p.y,p.z) || !actorState())return false;
                if(Protection.cantInteract(player,stack,p.x,p.y,p.z,side) || !actorState())return false;
                if(!player.canPlayerEdit(p.x,p.y,p.z,side,stack) || !actorState())return false;
            }
            return true;
        }
        public boolean valid(int mask)
        {
            currentMask=mask;if(!state(mask))return false;
            TwoBlockMachineLayout.Position p=layout.base(),q=layout.dummy();
            AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(Math.min(p.x,q.x),Math.min(p.y,q.y),Math.min(p.z,q.z),
                    (double)Math.max(p.x,q.x)+1,(double)Math.max(p.y,q.y)+1,(double)Math.max(p.z,q.z)+1);
            return world.checkNoEntityCollision(bounds) && state(mask);
        }
        public boolean permitted(int part)
        {
            if(part<0 || part>1)return false;TwoBlockMachineLayout.Position p=part==0?layout.base():layout.dummy();int mask=currentMask;
            if(!player.canPlayerEdit(p.x,p.y,p.z,side,stack) || !valid(mask))return false;
            if(Protection.cantBreak(player,p.x,p.y,p.z) || !valid(mask))return false;
            if(Protection.cantInteract(player,stack,p.x,p.y,p.z,side) || !valid(mask))return false;
            return player.canPlayerEdit(p.x,p.y,p.z,side,stack) && valid(mask);
        }
        boolean authorized(int mask)
        {if(!valid(mask))return false;for(int part=0;part<2;part++)if(!permitted(part) || !valid(mask))return false;return true;}
        public boolean place(int part)
        {
            if(part==0){TwoBlockMasterWorldWrite.Outcome o=TwoBlockMasterWorldWrite.install(world,master,a);masterReceipt=o.receipt;uncertainMaster=o.result==TwoBlockMasterWorldWrite.Result.UNCERTAIN;return o.result==TwoBlockMasterWorldWrite.Result.INSTALLED;}
            if(part==1){TwoBlockDummyWorldWrite.Outcome o=TwoBlockDummyWorldWrite.installWithReceipt(world,dummy,b);dummyReceipt=o.receipt;uncertainDummy=o.result==TwoBlockDummyWorldWrite.Result.UNCERTAIN;return o.result==TwoBlockDummyWorldWrite.Result.INSTALLED;}
            return false;
        }
        boolean pairCurrent()
        {
            if(!valid(3))return false;TwoBlockMachineLayout.Position p=layout.base(),q=layout.dummy();
            return TwoBlockMachineResolver.partner(world,master,dummy,world.getTileEntity(p.x,p.y,p.z))==world.getTileEntity(q.x,q.y,q.z) && valid(3);
        }
        public boolean finish()
        {return pairCurrent() && (event==null || event.allowed()) && pairCurrent();}
        /** Never remove a foreign or modified write when an authorization was revoked. */
        boolean cleanUnowned()
        {
            boolean second=rollback(1),first=rollback(0);
            return second && first && valid(0);
        }
        private boolean ownedState(TileEntity primary,NBTTagCompound expected)
        {
            if(!actorState() || dummyReceipt==null || !dummyReceipt.isCurrent())return false;
            TwoBlockMachineLayout.Position p=layout.base(),q=layout.dummy();
            if(!world.blockExists(p.x,p.y,p.z) || world.getBlock(p.x,p.y,p.z)!=master
                    || world.getBlockMetadata(p.x,p.y,p.z)!=0 || world.getTileEntity(p.x,p.y,p.z)!=primary
                    || primary.getWorldObj()!=world || primary.isInvalid())return false;
            if(primary instanceof TileEntityTeslaCoil)
            {TileEntityTeslaCoil t=(TileEntityTeslaCoil)primary;if(!t.hasOwner() || !t.isEmptyForRemoval())return false;}
            else if(primary instanceof TileEntityGunTurretPrototype)
            {TileEntityGunTurretPrototype t=(TileEntityGunTurretPrototype)primary;if(!t.hasOwner() || !t.isEmptyForRemoval())return false;}
            else return false;
            if(!(primary instanceof TileEntityIEBase))return false;
            NBTTagCompound actual=new NBTTagCompound();((TileEntityIEBase)primary).writeCustomNBT(actual,false);
            AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(Math.min(p.x,q.x),Math.min(p.y,q.y),Math.min(p.z,q.z),
                    (double)Math.max(p.x,q.x)+1,(double)Math.max(p.y,q.y)+1,(double)Math.max(p.z,q.z)+1);
            if(!expected.equals(actual) || !world.checkNoEntityCollision(bounds)
                    || TwoBlockMachineResolver.partner(world,master,dummy,primary)!=world.getTileEntity(q.x,q.y,q.z)
                    || !dummyReceipt.isCurrent() || !actorState())return false;
            NBTTagCompound after=new NBTTagCompound();((TileEntityIEBase)primary).writeCustomNBT(after,false);
            boolean stillEmpty=primary instanceof TileEntityTeslaCoil?((TileEntityTeslaCoil)primary).isEmptyForRemoval()
                    :((TileEntityGunTurretPrototype)primary).isEmptyForRemoval();
            return expected.equals(after) && stillEmpty && actorState();
        }
        boolean assignOwner()
        {
            TwoBlockMachineLayout.Position p=layout.base();TileEntity primary=world.getTileEntity(p.x,p.y,p.z);
            if(primary instanceof TileEntityTeslaCoil)((TileEntityTeslaCoil)primary).setOwner(player);
            else if(primary instanceof TileEntityGunTurretPrototype)((TileEntityGunTurretPrototype)primary).setOwner(player);
            else return false;
            NBTTagCompound ownedData=new NBTTagCompound();((TileEntityIEBase)primary).writeCustomNBT(ownedData,false);
            if(!ownedState(primary,ownedData))return false;
            // Access callbacks can mutate the pair; revalidate after each call.
            for(TwoBlockMachineLayout.Position part:new TwoBlockMachineLayout.Position[]{layout.base(),layout.dummy()})
            {
                if(!player.canPlayerEdit(part.x,part.y,part.z,side,stack) || !ownedState(primary,ownedData))return false;
                if(Protection.cantBreak(player,part.x,part.y,part.z) || !ownedState(primary,ownedData))return false;
                if(Protection.cantInteract(player,stack,part.x,part.y,part.z,side) || !ownedState(primary,ownedData))return false;
            }
            // World writes used client-update-only flags; notify adjacent redstone and
            // automation after the pair and owner are stable, then check again.
            world.notifyBlocksOfNeighborChange(p.x,p.y,p.z,master);
            if(!ownedState(primary,ownedData))return false;
            TwoBlockMachineLayout.Position q=layout.dummy();
            world.notifyBlocksOfNeighborChange(q.x,q.y,q.z,dummy);
            return ownedState(primary,ownedData);
        }
        public boolean rollback(int part)
        {
            if(part==0)return !uncertainMaster && (masterReceipt==null?air(layout.base()):rollbackAuthorized() && masterReceipt.rollback()==TwoBlockMasterWorldWrite.RollbackResult.RESTORED);
            if(part==1)return !uncertainDummy && (dummyReceipt==null?air(layout.dummy()):rollbackAuthorized() && dummyReceipt.rollback()==TwoBlockDummyWorldWrite.RollbackResult.RESTORED);
            return false;
        }
    }
}
