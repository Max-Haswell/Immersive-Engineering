package blusunrize.immersiveengineering.common.blocks.turret;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Read-only adapter; clear space is a snapshot, never an ownership or placement grant. */
public final class TurretMotionWorldClearance
{
    private TurretMotionWorldClearance() {}
    public static boolean clear(final World world,int x,int y,int z)
    {
        if(world==null)return false;
        try
        {
            return TurretMotionEnvelope.clear(new TurretMotionEnvelope.Space()
            {
                public boolean loaded(int x,int y,int z){return world.blockExists(x,y,z);}
                public boolean empty(int x,int y,int z)
                {return world.blockExists(x,y,z) && world.getBlock(x,y,z)==Blocks.air && world.getBlockMetadata(x,y,z)==0 && world.getTileEntity(x,y,z)==null;}
            },x,y,z,world.getActualHeight());
        }
        catch(RuntimeException failure){return false;}
    }
}
