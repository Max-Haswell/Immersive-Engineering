package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** ItemBlock bridge: Forge snapshots and stack accounting are owned by the caller. */
final class TwoBlockTeslaItemPlacement
{
    private TwoBlockTeslaItemPlacement() {}
    static boolean place(World world,EntityPlayer player,ItemStack stack,Block base,int x,int y,int z,int side)
    {
        if(world==null || player==null || stack==null || player.isDead || player.worldObj!=world
                || player.getHeldItem()!=stack || stack.stackSize<=0 || side<0 || side>=6)return false;
        TwoBlockMachineLayout layout=TwoBlockMachineLayout.tesla(x,y,z,side,world.getActualHeight());
        if(layout==null)return false;
        // The client only predicts acceptance; authoritative placement and debit are server-side.
        if(world.isRemote)return true;
        if(!(base instanceof BlockTeslaCoil) || !(IEContent.blockTwoBlockMachineDummy instanceof BlockTwoBlockMachineDummy)
                || player.getGameProfile()==null || player.getGameProfile().getId()==null || player.getGameProfile().getName()==null
                || !world.captureBlockSnapshots || !world.capturedBlockSnapshots.isEmpty())return false;
        TwoBlockForgePlacementEvent event=TwoBlockForgePlacementEvent.capture(world,player,layout,side);
        if(event==null)return false;
        // The outer Forge hook normally blindly restores its snapshots on cancellation.
        // Our event and conditional receipts own this transaction instead. Restore the
        // previous flag even if an external handler throws; never clear foreign snapshots.
        boolean capture=world.captureBlockSnapshots;
        world.captureBlockSnapshots=false;
        try
        {
            TwoBlockPlayerPlacement.Attempt attempt=TwoBlockPlayerPlacement.begin(world,player,stack,layout,
                    base,(BlockTwoBlockMachineDummy)IEContent.blockTwoBlockMachineDummy,side,event);
            if(attempt.result==TwoBlockPlayerPlacement.Result.REJECTED)return false;
            if(attempt.result==TwoBlockPlayerPlacement.Result.UNCERTAIN)return true;
            TwoBlockPlayerPlacement.CommitResult committed=attempt.commitOwner();
            // True also covers uncertain writes: the ItemBlock caller must debit once
            // rather than refunding an item while a machine may remain in the world.
            return committed!=TwoBlockPlayerPlacement.CommitResult.ABORTED;
        }
        finally {world.captureBlockSnapshots=capture;}
    }
}
