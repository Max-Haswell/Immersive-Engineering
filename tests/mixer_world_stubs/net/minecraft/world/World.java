package net.minecraft.world;
import java.util.HashMap;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityFluidPipe;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
public class World {
    private static class State { Block b; int m; TileEntity tile; State(Block b,int m,TileEntity t) {this.b=b;this.m=m;tile=t;} }
    private final HashMap<String,State> blocks=new HashMap<String,State>();
    public final HashSet<String> unloaded=new HashSet<String>();
    public boolean isRemote,restoringBlockSnapshots; public int failOnSet=-1, setCalls;
    public int hookOnSet=-1; public Runnable onSet,onGetTile;
    public static String key(int x,int y,int z) { return x+","+y+","+z; }
    public int getActualHeight() { return 256; }
    public boolean blockExists(int x,int y,int z) { return !unloaded.contains(key(x,y,z)); }
    public void putTile(int x,int y,int z,Block block,TileEntity tile) { putTile(x,y,z,block,0,tile); }
    public void putTile(int x,int y,int z,Block block,int meta,TileEntity tile) { tile.worldObj=this; tile.xCoord=x; tile.yCoord=y; tile.zCoord=z; blocks.put(key(x,y,z),new State(block,meta,tile)); }
    public void remove(int x,int y,int z) { blocks.remove(key(x,y,z)); }
    public Block getBlock(int x,int y,int z) { State s=blocks.get(key(x,y,z)); return s==null?null:s.b; }
    public int getBlockMetadata(int x,int y,int z) { State s=blocks.get(key(x,y,z)); return s==null?0:s.m; }
    public TileEntity getTileEntity(int x,int y,int z) { State s=blocks.get(key(x,y,z)); TileEntity tile=s==null?null:s.tile; if(onGetTile!=null)onGetTile.run(); return tile; }
    public boolean setBlock(int x,int y,int z,Block b,int meta,int flags) {
        setCalls++; if (setCalls==failOnSet) return false;
        TileEntity t=b==TileEntityMixer.PIPE?new TileEntityFluidPipe():b==TileEntityMixer.MACHINE?new TileEntityMixer():null;
        if(t!=null) { t.worldObj=this; t.xCoord=x; t.yCoord=y; t.zCoord=z; }
        blocks.put(key(x,y,z),new State(b,meta,t));
        if (setCalls == hookOnSet && onSet != null) onSet.run();
        return true;
    }
    public void markBlockForUpdate(int x,int y,int z) {}
}
