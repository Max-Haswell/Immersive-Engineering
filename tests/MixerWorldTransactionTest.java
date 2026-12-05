import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerDisassembly;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerFormation;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class MixerWorldTransactionTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static final int X=10,Y=20,Z=30;
    static World prepared(int facing, boolean mirror) {
        World world=new World();
        for(int h=-1;h<=1;h++) for(int l=-1;l<=1;l++) for(int w=-1;w<=1;w++) {
            ItemStack s=TileEntityMixer.getComponent((h+1)*9+(l+1)*3+w+1); if(s==null) continue;
            int[] d=MixerLayout.offset(h,l,w,facing,mirror);
            check(world.setBlock(X+d[0],Y+d[1],Z+d[2],Block.getBlockFromItem(s.getItem()),s.getItemDamage(),3));
        }
        world.setCalls=0; return world;
    }
    static void originals(World world,int facing,boolean mirror) {
        for(int h=-1;h<=1;h++) for(int l=-1;l<=1;l++) for(int w=-1;w<=1;w++) {
            ItemStack s=TileEntityMixer.getComponent((h+1)*9+(l+1)*3+w+1); if(s==null) continue;
            int[] d=MixerLayout.offset(h,l,w,facing,mirror);
            check(world.getBlock(X+d[0],Y+d[1],Z+d[2])==Block.getBlockFromItem(s.getItem()));
        }
    }
    static void formed(World world,int facing,boolean mirror) {
        for(int h=-1;h<=1;h++) for(int l=-1;l<=1;l++) for(int w=-1;w<=1;w++) {
            int pos=(h+1)*9+(l+1)*3+w+1; if(TileEntityMixer.getComponent(pos)==null) continue;
            int[] d=MixerLayout.offset(h,l,w,facing,mirror);
            check(world.getBlock(X+d[0],Y+d[1],Z+d[2])==TileEntityMixer.MACHINE);
            TileEntityMixer t=(TileEntityMixer)world.getTileEntity(X+d[0],Y+d[1],Z+d[2]);
            check(t.formed && t.pos==pos && t.facing==facing && t.mirrored==mirror);
        }
    }
    public static void main(String[] args) {
        EntityPlayer player=new EntityPlayer();
        for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true}) {
            World world=prepared(facing,mirror);
            check(MixerFormation.form(world,X,Y,Z,facing,mirror,player,TileEntityMixer.MACHINE,14)); formed(world,facing,mirror);
            TileEntityMixer center=(TileEntityMixer)world.getTileEntity(X,Y,Z);
            center.empty=false; check(!MixerDisassembly.dismantle(world,center,player)); formed(world,facing,mirror);
            center.empty=true; check(MixerDisassembly.dismantle(world,center,player)); originals(world,facing,mirror);
        }
        World denied=prepared(2,false); Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
        check(!MixerFormation.form(denied,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(denied,2,false);
        Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
        World pipe=prepared(2,false); int[] p=MixerLayout.offset(-1,-1,0,2,false);
        ((TileEntityFluidPipe)pipe.getTileEntity(X+p[0],Y+p[1],Z+p[2])).sideConfig[0]=1;
        check(!MixerFormation.form(pipe,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(pipe,2,false);
        World failure=prepared(2,false); failure.failOnSet=5;
        check(!MixerFormation.form(failure,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(failure,2,false);
        World unload=prepared(2,false); unload.unloaded.add(World.key(X,Y,Z));
        check(!MixerFormation.form(unload,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(unload,2,false);
        World broken=prepared(2,false); check(MixerFormation.form(broken,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14));
        TileEntityMixer center=(TileEntityMixer)broken.getTileEntity(X,Y,Z); broken.setCalls=0; broken.failOnSet=6;
        check(!MixerDisassembly.dismantle(broken,center,player)); formed(broken,2,false);
        center=(TileEntityMixer)broken.getTileEntity(X,Y,Z); broken.failOnSet=-1;
        Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
        check(!MixerDisassembly.dismantle(broken,center,player)); formed(broken,2,false);
    }
}
