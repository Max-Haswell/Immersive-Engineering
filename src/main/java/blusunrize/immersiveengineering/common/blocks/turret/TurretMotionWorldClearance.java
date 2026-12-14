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
        try {return TurretMotionEnvelope.clear(space(world),x,y,z,world.getActualHeight());}
        catch(RuntimeException failure){return false;}
    }
    /** Snapshot for one pose only: never sufficient for a moving or newly placed turret. */
    public static boolean clearPose(final World world,int x,int y,int z,double yaw,double pitch)
    {
        if(world==null)return false;
        try {return TurretPoseClearance.clear(space(world),x,y,z,world.getActualHeight(),yaw,pitch);}
        catch(RuntimeException failure){return false;}
    }
    /** Only a read-only snapshot for this particular interpolated movement. */
    public static boolean clearSweep(final World world,int x,int y,int z,double yaw0,double pitch0,double yaw1,double pitch1)
    {
        if(world==null)return false;
        try {return TurretPoseClearance.clearSweep(space(world),x,y,z,world.getActualHeight(),yaw0,pitch0,yaw1,pitch1);}
        catch(RuntimeException failure){return false;}
    }
    private static TurretMotionEnvelope.Space space(final World world)
    {
        return new TurretMotionEnvelope.Space()
        {
            public boolean loaded(int x,int y,int z){return world.blockExists(x,y,z);}
            public boolean empty(int x,int y,int z)
            {return world.blockExists(x,y,z) && world.getBlock(x,y,z)==Blocks.air && world.getBlockMetadata(x,y,z)==0 && world.getTileEntity(x,y,z)==null;}
        };
    }
}
