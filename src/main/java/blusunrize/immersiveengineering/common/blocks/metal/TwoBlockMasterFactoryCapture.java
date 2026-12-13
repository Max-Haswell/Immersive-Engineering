package blusunrize.immersiveengineering.common.blocks.metal;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Identifies the fresh prototype tile created during one guarded write. */
final class TwoBlockMasterFactoryCapture
{
    private static final ThreadLocal<TwoBlockMasterFactoryCapture> ACTIVE=new ThreadLocal<TwoBlockMasterFactoryCapture>();
    private final World world;private TileEntity tile;private boolean ambiguous;
    private TwoBlockMasterFactoryCapture(World world){this.world=world;}
    static TwoBlockMasterFactoryCapture begin(World world)
    {
        if(ACTIVE.get()!=null || !TwoBlockWorldWriteGuard.enter())return null;
        TwoBlockMasterFactoryCapture capture=new TwoBlockMasterFactoryCapture(world);ACTIVE.set(capture);return capture;
    }
    static void created(World world,TileEntity tile)
    {
        TwoBlockMasterFactoryCapture capture=ACTIVE.get();
        if(capture!=null && capture.world==world){if(capture.tile!=null)capture.ambiguous=true;else capture.tile=tile;}
    }
    boolean owns(TileEntity candidate){return !ambiguous && tile!=null && tile==candidate;}
    void end(){if(ACTIVE.get()==this){ACTIVE.remove();TwoBlockWorldWriteGuard.exit();}}
}
