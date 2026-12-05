import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchLayout;
import blusunrize.immersiveengineering.common.blocks.multiblocks.AutoWorkbenchStructureCheck;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityConveyorBelt;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class AutoWorkbenchStructureCheckTest {
    static final int X=10,Y=20,Z=30;
    static final EntityPlayer player=new EntityPlayer();
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static World prepared(int facing,boolean mirror) {
        World world=new World(); player.worldObj=world; player.distance=0; player.edit=true;
        for(int i=0;i<18;i++) {
            AutoWorkbenchLayout.Part part=AutoWorkbenchLayout.part(i/9-1,i%9/3,i%3-1);
            int[] d=AutoWorkbenchLayout.partOffset(i,facing,mirror);
            Block b=AutoWorkbenchStructureCheck.componentBlock(part); int meta=AutoWorkbenchStructureCheck.componentMeta(part);
            if(part==AutoWorkbenchLayout.Part.CONVEYOR) world.putTile(X+d[0],Y+d[1],Z+d[2],b,meta,new TileEntityConveyorBelt());
            else world.setBlock(X+d[0],Y+d[1],Z+d[2],b,meta,3);
        }
        world.setCalls=0; return world;
    }
    static boolean can(World w,int facing,boolean mirror) { return AutoWorkbenchStructureCheck.canForm(w,X,Y,Z,facing,mirror,player); }
    public static void main(String[] args) {
        for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true}) {
            World w=prepared(facing,mirror); check(can(w,facing,mirror)); check(w.setCalls==0);
            int[] d=AutoWorkbenchLayout.partOffset(14,facing,mirror);
            TileEntityConveyorBelt belt=(TileEntityConveyorBelt)w.getTileEntity(X+d[0],Y+d[1],Z+d[2]);
            belt.transportUp=true; check(!can(w,facing,mirror)); belt.transportUp=false;
            belt.transportDown=true; check(!can(w,facing,mirror)); belt.transportDown=false;
            belt.dropping=true; check(!can(w,facing,mirror)); belt.dropping=false;
            belt.facing=1; check(!can(w,facing,mirror)); belt.facing=5; check(can(w,facing,mirror));
            Protection.blockedX=X+d[0]; Protection.blockedY=Y+d[1]; Protection.blockedZ=Z+d[2];
            check(!can(w,facing,mirror)); Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
            w.unloaded.add(World.key(X+d[0],Y+d[1],Z+d[2])); check(!can(w,facing,mirror));
        }
        World w=prepared(2,false); player.distance=65; check(!can(w,2,false)); player.distance=0;
        player.worldObj=new World(); check(!can(w,2,false)); player.worldObj=w;
        player.edit=false; check(!can(w,2,false)); player.edit=true;
        w.isRemote=true; check(!can(w,2,false)); w.isRemote=false;
        check(!can(w,1,false));
        int[] d=AutoWorkbenchLayout.partOffset(14,2,false);
        w.putTile(X+d[0],Y+d[1],Z+d[2],AutoWorkbenchStructureCheck.componentBlock(AutoWorkbenchLayout.Part.CONVEYOR),11,new TileEntity());
        check(!can(w,2,false));
        w=prepared(2,false); w.remove(X,Y,Z); check(!can(w,2,false));
        check(!AutoWorkbenchStructureCheck.canForm(w,X,0,Z,2,false,player));
    }
}
