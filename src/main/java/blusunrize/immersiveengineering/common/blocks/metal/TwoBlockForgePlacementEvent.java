package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.BlockEvent;

/** Explicit snapshot-backed Forge event for the internal adapter; does not restore snapshots. */
final class TwoBlockForgePlacementEvent implements TwoBlockPlayerPlacement.PlacementEvent
{
    private final EntityPlayer player;private final ForgeDirection side;private final List<BlockSnapshot> snapshots;
    private boolean called;
    private TwoBlockForgePlacementEvent(EntityPlayer player,ForgeDirection side,List<BlockSnapshot> snapshots)
    {this.player=player;this.side=side;this.snapshots=snapshots;}
    /** Capture only loaded air cells, before either part is written. */
    static TwoBlockForgePlacementEvent capture(World world,EntityPlayer player,TwoBlockMachineLayout layout,int side)
    {
        if(world==null || world.isRemote || player==null || player.worldObj!=world || layout==null || side<0 || side>=6)return null;
        try
        {
            ForgeDirection direction=ForgeDirection.getOrientation(side),opposite=direction.getOpposite();
            TwoBlockMachineLayout.Position base=layout.base(),aux=layout.dummy();
            long ax=(long)base.x+opposite.offsetX,ay=(long)base.y+opposite.offsetY,az=(long)base.z+opposite.offsetZ;
            if(ax<Integer.MIN_VALUE || ax>Integer.MAX_VALUE || az<Integer.MIN_VALUE || az>Integer.MAX_VALUE
                    || ay<0 || ay>=world.getActualHeight() || !world.blockExists((int)ax,(int)ay,(int)az))return null;
            ArrayList<BlockSnapshot> snapshots=new ArrayList<BlockSnapshot>();
            for(TwoBlockMachineLayout.Position p:new TwoBlockMachineLayout.Position[]{base,aux})
            {
                if(p.y<0 || p.y>=world.getActualHeight() || !world.blockExists(p.x,p.y,p.z)
                        || world.getBlock(p.x,p.y,p.z)!=Blocks.air || world.getBlockMetadata(p.x,p.y,p.z)!=0
                        || world.getTileEntity(p.x,p.y,p.z)!=null)return null;
                snapshots.add(BlockSnapshot.getBlockSnapshot(world,p.x,p.y,p.z));
            }
            return new TwoBlockForgePlacementEvent(player,direction,snapshots);
        }
        catch(RuntimeException failure){return null;}
    }
    @Override public boolean allowed()
    {
        if(called)return false;called=true;
        BlockEvent.MultiPlaceEvent event=ForgeEventFactory.onPlayerMultiBlockPlace(player,snapshots,side);
        return event!=null && !event.isCanceled();
    }
}
