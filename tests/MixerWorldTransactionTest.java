import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerDisassembly;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerFormation;
import blusunrize.immersiveengineering.common.blocks.multiblocks.MixerLayout;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class MixerWorldTransactionTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static final int X=10,Y=20,Z=30;
    static final EntityPlayer player=new EntityPlayer();
    static World prepared(int facing, boolean mirror) {
        World world=new World(); player.worldObj=world; player.distance=0;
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
        for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true}) {
            World world=prepared(facing,mirror);
            int[] pipeOffset=MixerLayout.offset(-1,-1,0,facing,mirror);
            ((TileEntityFluidPipe)world.getTileEntity(X+pipeOffset[0],Y+pipeOffset[1],Z+pipeOffset[2])).extra=42;
            check(MixerFormation.form(world,X,Y,Z,facing,mirror,player,TileEntityMixer.MACHINE,14)); formed(world,facing,mirror);
            TileEntityMixer pipePart=(TileEntityMixer)world.getTileEntity(X+pipeOffset[0],Y+pipeOffset[1],Z+pipeOffset[2]);
            NBTTagCompound saved=new NBTTagCompound(); pipePart.writeToNBT(saved); pipePart.setOriginalTileData(null); pipePart.readFromNBT(saved);
            NBTTagCompound copy=pipePart.getOriginalTileData(); copy.setInteger("extra",999);
            check(pipePart.getOriginalTileData().getInteger("extra")==42);
            TileEntityMixer center=(TileEntityMixer)world.getTileEntity(X,Y,Z);
            center.empty=false; check(!MixerDisassembly.dismantle(world,center,player)); formed(world,facing,mirror);
            center.empty=true; check(MixerDisassembly.dismantle(world,center,player)); originals(world,facing,mirror);
            check(((TileEntityFluidPipe)world.getTileEntity(X+pipeOffset[0],Y+pipeOffset[1],Z+pipeOffset[2])).extra==42);
        }
        World remote=prepared(2,false); player.distance=65;
        check(!MixerFormation.form(remote,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(remote,2,false);
        player.distance=0; player.worldObj=new World();
        check(!MixerFormation.form(remote,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(remote,2,false);
        player.worldObj=remote;
        check(MixerFormation.form(remote,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14));
        TileEntityMixer remoteCenter=(TileEntityMixer)remote.getTileEntity(X,Y,Z);
        player.distance=65; check(!MixerDisassembly.dismantle(remote,remoteCenter,player)); formed(remote,2,false);
        player.distance=0; player.worldObj=new World(); check(!MixerDisassembly.dismantle(remote,remoteCenter,player)); formed(remote,2,false);
        final World moving=prepared(2,false); moving.hookOnSet=1;
        moving.onSet=new Runnable() { public void run() { player.distance=65; }};
        check(!MixerFormation.form(moving,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(moving,2,false);
        World denied=prepared(2,false); Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
        check(!MixerFormation.form(denied,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(denied,2,false);
        Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
        World pipe=prepared(2,false); int[] p=MixerLayout.offset(-1,-1,0,2,false);
        ((TileEntityFluidPipe)pipe.getTileEntity(X+p[0],Y+p[1],Z+p[2])).sideConfig[0]=1;
        check(!MixerFormation.form(pipe,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(pipe,2,false);
        // A callback changes a pipe after preflight; the transaction must not erase that change.
        final World pipeRace=prepared(2,false); final int[] pipePos=MixerLayout.offset(-1,-1,0,2,false);
        pipeRace.hookOnSet=1; pipeRace.onSet=new Runnable() { public void run() {
            ((TileEntityFluidPipe)pipeRace.getTileEntity(X+pipePos[0],Y+pipePos[1],Z+pipePos[2])).sideConfig[0]=1;
        }};
        check(!MixerFormation.form(pipeRace,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(pipeRace,2,false);
        check(((TileEntityFluidPipe)pipeRace.getTileEntity(X+pipePos[0],Y+pipePos[1],Z+pipePos[2])).sideConfig[0]==1);
        final World permissionRace=prepared(2,false); permissionRace.hookOnSet=1;
        permissionRace.onSet=new Runnable() { public void run() { Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z; }};
        check(!MixerFormation.form(permissionRace,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(permissionRace,2,false);
        Protection.blockedX=999; Protection.blockedY=999; Protection.blockedZ=999;
        World failure=prepared(2,false); failure.failOnSet=5;
        check(!MixerFormation.form(failure,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(failure,2,false);
        World unload=prepared(2,false); unload.unloaded.add(World.key(X,Y,Z));
        check(!MixerFormation.form(unload,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14)); originals(unload,2,false);
        World noSnapshot=prepared(2,false); check(MixerFormation.form(noSnapshot,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14));
        int[] missingPipe=MixerLayout.offset(-1,-1,0,2,false);
        ((TileEntityMixer)noSnapshot.getTileEntity(X+missingPipe[0],Y+missingPipe[1],Z+missingPipe[2])).setOriginalTileData(null);
        check(!MixerDisassembly.dismantle(noSnapshot,(TileEntityMixer)noSnapshot.getTileEntity(X,Y,Z),player)); formed(noSnapshot,2,false);
        World broken=prepared(2,false); check(MixerFormation.form(broken,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14));
        TileEntityMixer center=(TileEntityMixer)broken.getTileEntity(X,Y,Z); broken.setCalls=0; broken.failOnSet=6;
        check(!MixerDisassembly.dismantle(broken,center,player)); formed(broken,2,false);
        center=(TileEntityMixer)broken.getTileEntity(X,Y,Z); broken.failOnSet=-1;
        final World dismantleRace=prepared(2,false);
        check(MixerFormation.form(dismantleRace,X,Y,Z,2,false,player,TileEntityMixer.MACHINE,14));
        final TileEntityMixer changedCenter=(TileEntityMixer)dismantleRace.getTileEntity(X,Y,Z);
        dismantleRace.setCalls=0; dismantleRace.hookOnSet=1;
        dismantleRace.onSet=new Runnable() { public void run() { changedCenter.empty=false; }};
        check(!MixerDisassembly.dismantle(dismantleRace,changedCenter,player)); formed(dismantleRace,2,false);
        check(!changedCenter.empty); // The failed position was never touched, so do not restore stale NBT.
        Protection.blockedX=X; Protection.blockedY=Y; Protection.blockedZ=Z;
        check(!MixerDisassembly.dismantle(broken,center,player)); formed(broken,2,false);
    }
}
