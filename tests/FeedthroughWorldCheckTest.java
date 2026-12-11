import blusunrize.immersiveengineering.api.energy.ImmersiveNetHandler;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.blocks.feedthrough.FeedthroughWorldCheck;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import com.gamerforea.immersiveengineering.Protection;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class FeedthroughWorldCheckTest {
    static void check(boolean b) { if(!b) throw new AssertionError(); }
    static ChunkCoordinates coord(int x,int y,int z) { return new ChunkCoordinates(x,y,z); }
    static class Fixture {
        World world=new World(); EntityPlayer player=new EntityPlayer(world); Block middle=new Block();
        TileEntityConnectorLV a=new TileEntityConnectorLV(), b=new TileEntityConnectorLV();
        ChunkCoordinates first=coord(10,40,10), mid, last; int side;
        Fixture(int side) {
            this.side=side; ForgeDirection d=ForgeDirection.getOrientation(side);
            mid=coord(10+d.offsetX,40+d.offsetY,10+d.offsetZ); last=coord(10+2*d.offsetX,40+2*d.offsetY,10+2*d.offsetZ);
            a.facing=side; b.facing=side^1; world.blocks.put(first,IEContent.blockMetalDevice); world.blocks.put(mid,middle); world.blocks.put(last,IEContent.blockMetalDevice);
            world.tiles.put(first,a); world.tiles.put(last,b);
        }
        boolean check() { return FeedthroughWorldCheck.canForm(world,10,40,10,side,player); }
    }
    public static void main(String[] args) {
        for(int side=0;side<6;side++) check(new Fixture(side).check());
        Fixture f=new Fixture(3); f.world.unloaded.add(f.mid); check(!f.check()); f.world.unloaded.clear();
        Protection.denied=f.last; check(!f.check()); Protection.denied=null;
        f.player.edit=false; check(!f.check()); f.player.edit=true;
        f.player.distance=65; check(!f.check()); f.player.distance=0;
        f.world.isRemote=true; check(!f.check()); f.world.isRemote=false;
        f.b.facing=3; check(!f.check()); f.b.facing=2;
        f.b.energyStored=1; check(!f.check()); f.b.energyStored=0;
        f.a.currentTickAccepted=1; check(!f.check()); f.a.currentTickAccepted=0;
        f.a.limiter=new Object(); check(!f.check()); f.a.limiter=null;
        ImmersiveNetHandler.INSTANCE.connections.put(f.first,new HashSet<ImmersiveNetHandler.Connection>(Arrays.asList(new ImmersiveNetHandler.Connection())));
        check(!f.check()); ImmersiveNetHandler.INSTANCE.connections.clear();
        f.middle.tile=true; check(!f.check()); f.middle.tile=false;
        f.middle.opaque=false; check(!f.check()); f.middle.opaque=true;
        f.world.metas.put(f.last,2); check(!f.check()); f.world.metas.clear();
        f.world.tiles.put(f.last,new TileEntityConnectorMV()); check(!f.check()); f.world.tiles.put(f.last,f.b);
        check(f.check());
        Protection.hook=new Runnable(){public void run(){throw new IllegalStateException("failed protection");}};
        check(!f.check());Protection.hook=null;check(f.check());
        final Fixture changing=f;
        Protection.hook=new Runnable(){public void run(){changing.world.unloaded.add(changing.mid);}};
        check(!f.check());Protection.hook=null;f.world.unloaded.clear();
        f.player.held=new net.minecraft.item.ItemStack();
        Protection.hook=new Runnable(){public void run(){changing.player.held.count--;}};
        check(!f.check());Protection.hook=null;f.player.held=null;
        Protection.hook=new Runnable(){public void run(){changing.player.distance=100;}};
        check(!f.check());Protection.hook=null;f.player.distance=0;
        Protection.hook=new Runnable(){public void run(){changing.world.blocks.put(changing.mid,new Block());}};
        check(!f.check());Protection.hook=null;f.world.blocks.put(f.mid,f.middle);
        Protection.hook=new Runnable(){public void run(){changing.world.tiles.put(changing.last,new TileEntityConnectorLV());}};
        check(!f.check());Protection.hook=null;f.world.tiles.put(f.last,f.b);
        Protection.hook=new Runnable(){public void run(){changing.world.metas.put(changing.mid,1);}};
        check(!f.check());Protection.hook=null;f.world.metas.clear();
        Protection.hook=new Runnable(){public void run(){changing.world.isRemote=true;}};
        check(!f.check());Protection.hook=null;f.world.isRemote=false;
        f.b.energyStored=1;
        Protection.hook=new Runnable(){public void run(){changing.b.energyStored=0;}};
        check(!f.check());Protection.hook=null;f.b.energyStored=0;
        final int[] transientCalls={0};
        Protection.hook=new Runnable(){public void run(){transientCalls[0]++;changing.b.energyStored=transientCalls[0]==1?1:0;}};
        check(!f.check() && transientCalls[0]==1); Protection.hook=null;f.b.energyStored=0;
        final int[] wireCalls={0};
        Protection.hook=new Runnable(){public void run(){wireCalls[0]++;ImmersiveNetHandler.INSTANCE.connections.put(changing.first,new HashSet<ImmersiveNetHandler.Connection>(Arrays.asList(new ImmersiveNetHandler.Connection())));}};
        check(!f.check() && wireCalls[0]==1); Protection.hook=null;ImmersiveNetHandler.INSTANCE.connections.clear();
        f.player.distance=Double.NaN;check(!f.check());f.player.distance=0;
        check(!FeedthroughWorldCheck.canForm(f.world,Integer.MAX_VALUE,40,10,5,f.player));
        check(!FeedthroughWorldCheck.canForm(f.world,10,255,10,1,f.player));
    }
}
