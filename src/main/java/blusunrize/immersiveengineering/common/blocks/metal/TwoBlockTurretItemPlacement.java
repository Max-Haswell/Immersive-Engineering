package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.turret.TurretMotionWorldClearance;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** ItemBlock bridge: conditional receipts and the caller own snapshots and item accounting. */
final class TwoBlockTurretItemPlacement
{
    private TwoBlockTurretItemPlacement() {}
    private static int facing(float yaw)
    {
        if(Float.isNaN(yaw) || Float.isInfinite(yaw))return -1;
        int quadrant=(int)Math.floor((yaw%360)*4/360.0+.5)&3;
        return new int[]{TwoBlockMachineLayout.SOUTH,TwoBlockMachineLayout.WEST,TwoBlockMachineLayout.NORTH,TwoBlockMachineLayout.EAST}[quadrant];
    }
    static boolean place(final World world,EntityPlayer player,ItemStack stack,Block base,final int x,final int y,final int z,int side)
    {
        if(world==null || player==null || stack==null || player.isDead || player.worldObj!=world
                || player.getHeldItem()!=stack || stack.stackSize<=0 || side<0 || side>=6)return false;
        int direction=facing(player.rotationYaw);
        final TwoBlockMachineLayout layout=TwoBlockMachineLayout.turret(x,y,z,direction,world.getActualHeight());
        if(layout==null)return false;
        if(world.isRemote)return true;
        if(!(base instanceof BlockGunTurretPrototype) || !(IEContent.blockTwoBlockMachineDummy instanceof BlockTwoBlockMachineDummy)
                || player.getGameProfile()==null || player.getGameProfile().getId()==null || player.getGameProfile().getName()==null
                || !world.captureBlockSnapshots || !world.capturedBlockSnapshots.isEmpty())return false;
        final double idle=direction==TwoBlockMachineLayout.NORTH?0:direction==TwoBlockMachineLayout.SOUTH?180:direction==TwoBlockMachineLayout.WEST?90:-90;
        if(!TurretMotionWorldClearance.clearSweep(world,x,y,z,0,0,idle,0))return false;
        final TwoBlockForgePlacementEvent event=TwoBlockForgePlacementEvent.capture(world,player,layout,side);
        if(event==null)return false;
        TwoBlockPlayerPlacement.PlacementEvent guardedEvent=new TwoBlockPlayerPlacement.PlacementEvent()
        {
            public boolean allowed()
            {return TurretMotionWorldClearance.clearSweep(world,x,y,z,0,0,idle,0) && event.allowed()
                    && TurretMotionWorldClearance.clearSweep(world,x,y,z,0,0,idle,0);}
        };
        boolean capture=world.captureBlockSnapshots;world.captureBlockSnapshots=false;
        try
        {
            TwoBlockPlayerPlacement.Attempt attempt=TwoBlockPlayerPlacement.begin(world,player,stack,layout,
                    base,(BlockTwoBlockMachineDummy)IEContent.blockTwoBlockMachineDummy,side,guardedEvent);
            if(attempt.result==TwoBlockPlayerPlacement.Result.REJECTED)return false;
            if(attempt.result==TwoBlockPlayerPlacement.Result.UNCERTAIN)return true;
            return attempt.commitOwner()!=TwoBlockPlayerPlacement.CommitResult.ABORTED;
        }
        finally {world.captureBlockSnapshots=capture;}
    }
}
