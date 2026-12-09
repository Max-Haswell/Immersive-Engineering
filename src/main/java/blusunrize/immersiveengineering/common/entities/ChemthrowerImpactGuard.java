package blusunrize.immersiveengineering.common.entities;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** The built-in water effect modifies the block adjacent to the hit, not just the hit block. */
public final class ChemthrowerImpactGuard
{
    private ChemthrowerImpactGuard() {}
    /** Check the hit position itself; built-in water also checks its neighbour. */
    public static boolean canImpactBlock(World world,MovingObjectPosition hit,Protection.Owner owner,boolean extinguish)
    {
        if(extinguish) return canExtinguish(world,hit,owner);
        if(world==null || world.isRemote || hit==null || hit.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK || owner==null || hit.sideHit<0 || hit.sideHit>=6
                || hit.blockY<0 || hit.blockY>=world.getActualHeight()) return false;
        int x=hit.blockX,y=hit.blockY,z=hit.blockZ,side=hit.sideHit;
        if(!world.blockExists(x,y,z)) return false;
        BlockState state=new BlockState(world,x,y,z);
        if(owner.cantBreak(x,y,z)) return false;
        return !world.isRemote && hit.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK && hit.blockX==x && hit.blockY==y && hit.blockZ==z && hit.sideHit==side
                && y<world.getActualHeight() && state.matches(world);
    }
    /** Refuse an entity that moved, died or changed world during the permission callback. */
    public static boolean canAffectEntity(World world,MovingObjectPosition hit,Protection.Owner owner)
    {
        if(world==null || world.isRemote || hit==null || owner==null || hit.typeOfHit!=MovingObjectPosition.MovingObjectType.ENTITY || hit.entityHit==null) return false;
        Entity target=hit.entityHit; double x=target.posX,y=target.posY,z=target.posZ;
        if(!validEntity(world,target,x,y,z) || owner.cantDamage(target)) return false;
        return hit.typeOfHit==MovingObjectPosition.MovingObjectType.ENTITY && hit.entityHit==target && validEntity(world,target,x,y,z);
    }
    private static boolean validEntity(World world,Entity target,double x,double y,double z)
    {
        return !world.isRemote && target.worldObj==world && !target.isDead && target.posX==x && target.posY==y && target.posZ==z
                && x>=Integer.MIN_VALUE && x<Integer.MAX_VALUE && z>=Integer.MIN_VALUE && z<Integer.MAX_VALUE
                && y>=0 && y<world.getActualHeight()
                && world.blockExists(MathHelper.floor_double(x),MathHelper.floor_double(y),MathHelper.floor_double(z));
    }
    public static boolean canExtinguish(World world,MovingObjectPosition hit,Protection.Owner owner)
    {
        if(world==null || world.isRemote || hit==null || hit.typeOfHit!=MovingObjectPosition.MovingObjectType.BLOCK || owner==null || hit.sideHit<0 || hit.sideHit>=6)return false;
        final int hx=hit.blockX,hy=hit.blockY,hz=hit.blockZ,side=hit.sideHit;
        ForgeDirection direction=ForgeDirection.getOrientation(side);
        long x=(long)hx+direction.offsetX,y=(long)hy+direction.offsetY,z=(long)hz+direction.offsetZ;
        if(x<Integer.MIN_VALUE || x>Integer.MAX_VALUE || z<Integer.MIN_VALUE || z>Integer.MAX_VALUE
                || y<0 || y>=world.getActualHeight() || hy<0 || hy>=world.getActualHeight())return false;
        int bx=(int)x,by=(int)y,bz=(int)z;
        if(!unchanged(world,hit,hx,hy,hz,side,bx,by,bz)) return false;
        BlockState struck=new BlockState(world,hx,hy,hz), adjacent=new BlockState(world,bx,by,bz);
        if(owner.cantBreak(hx,hy,hz)) return false;
        if(!unchanged(world,hit,hx,hy,hz,side,bx,by,bz) || !struck.matches(world) || !adjacent.matches(world)
                || owner.cantBreak(bx,by,bz)) return false;
        return unchanged(world,hit,hx,hy,hz,side,bx,by,bz) && struck.matches(world) && adjacent.matches(world);
    }
    private static final class BlockState
    {
        final int x,y,z,meta; final Block block; final TileEntity tile;
        BlockState(World world,int x,int y,int z)
        { this.x=x; this.y=y; this.z=z; block=world.getBlock(x,y,z); meta=world.getBlockMetadata(x,y,z); tile=world.getTileEntity(x,y,z); }
        boolean matches(World world)
        { return world.blockExists(x,y,z) && world.getBlock(x,y,z)==block && world.getBlockMetadata(x,y,z)==meta && world.getTileEntity(x,y,z)==tile; }
    }
    private static boolean unchanged(World world,MovingObjectPosition hit,int hx,int hy,int hz,int side,int bx,int by,int bz)
    {
        return !world.isRemote && hit.typeOfHit==MovingObjectPosition.MovingObjectType.BLOCK && hit.blockX==hx && hit.blockY==hy && hit.blockZ==hz && hit.sideHit==side
                && hy>=0 && hy<world.getActualHeight() && by>=0 && by<world.getActualHeight()
                && world.blockExists(hx,hy,hz) && world.blockExists(bx,by,bz);
    }
}
