package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.world.World;

/** Identifies the one dummy tile created by a guarded world-write attempt. */
final class TwoBlockDummyFactoryCapture
{
    private static final ThreadLocal<TwoBlockDummyFactoryCapture> ACTIVE=new ThreadLocal<TwoBlockDummyFactoryCapture>();
    private final World world;
    private TileEntityTwoBlockMachineDummy tile;
    private boolean ambiguous;
    private TwoBlockDummyFactoryCapture(World world){this.world=world;}
    static TwoBlockDummyFactoryCapture begin(World world)
    {
        if(ACTIVE.get()!=null || !TwoBlockWorldWriteGuard.enter())return null;
        TwoBlockDummyFactoryCapture capture=new TwoBlockDummyFactoryCapture(world);ACTIVE.set(capture);return capture;
    }
    static void created(World world,TileEntityTwoBlockMachineDummy tile)
    {
        TwoBlockDummyFactoryCapture capture=ACTIVE.get();
        if(capture!=null && capture.world==world)
        {
            if(capture.tile!=null)capture.ambiguous=true;else capture.tile=tile;
        }
    }
    boolean owns(TileEntityTwoBlockMachineDummy value){return !ambiguous && tile!=null && tile==value;}
    void end(){if(ACTIVE.get()==this){ACTIVE.remove();TwoBlockWorldWriteGuard.exit();}}
}
