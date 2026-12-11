package blusunrize.immersiveengineering.common.blocks.fluidplacer;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Read-only server preflight for an air target. This does NOT establish that fluid flow is safe. */
public final class FluidPlacerWorldCheck
{
    private FluidPlacerWorldCheck() {}
    public static boolean canTarget(World world,TileEntity machine,Protection.TileOwner owner,
            FluidPlacerSearch.Pos target,int radius)
    {
        try { return canTargetChecked(world,machine,owner,target,radius); }
        catch (RuntimeException failure) { return false; }
    }
    private static boolean canTargetChecked(World world,TileEntity machine,Protection.TileOwner owner,
            FluidPlacerSearch.Pos target,int radius)
    {
        if(world==null || world.isRemote || machine==null || machine.getWorldObj()!=world || owner==null || !owner.hasOwner()
                || target==null || radius<1 || radius>64 || target.y<0 || target.y>=world.getActualHeight()
                || machine.yCoord<0 || machine.yCoord>=world.getActualHeight())return false;
        final int ox=machine.xCoord,oy=machine.yCoord,oz=machine.zCoord;
        long dx=(long)target.x-ox,dy=(long)target.y-oy,dz=(long)target.z-oz;
        if(dy>0 || Math.abs(dx)>=radius || Math.abs(dy)>=radius || Math.abs(dz)>=radius || dx*dx+dy*dy+dz*dz>=(long)radius*radius
                || (dx==0 && dy==0 && dz==0) || !unchanged(world,machine,target,ox,oy,oz))return false;
        NBTTagCompound ownerSnapshot=new NBTTagCompound(); owner.writeToNBT(ownerSnapshot);
        if(!owner.canInteract(null,ox,oy,oz,1)) return false;
        // Never call a second protection hook for a position unloaded or changed by the first.
        if(world.isRemote || machine.getWorldObj()!=world || !owner.hasOwner()
                || !sameOwner(owner,ownerSnapshot) || !unchanged(world,machine,target,ox,oy,oz)) return false;
        if(!owner.canInteract(null,target.x,target.y,target.z,1)) return false;
        return !world.isRemote && machine.getWorldObj()==world && owner.hasOwner()
                && sameOwner(owner,ownerSnapshot) && unchanged(world,machine,target,ox,oy,oz);
    }
    private static boolean sameOwner(Protection.TileOwner owner,NBTTagCompound snapshot)
    {
        NBTTagCompound current=new NBTTagCompound(); owner.writeToNBT(current); return snapshot.equals(current);
    }
    private static boolean unchanged(World world,TileEntity machine,FluidPlacerSearch.Pos target,int ox,int oy,int oz)
    {
        return machine.xCoord==ox && machine.yCoord==oy && machine.zCoord==oz
                && world.blockExists(ox,oy,oz)
                && world.getTileEntity(ox,oy,oz)==machine
                && world.blockExists(target.x,target.y,target.z) && world.isAirBlock(target.x,target.y,target.z)
                && world.getTileEntity(target.x,target.y,target.z)==null;
    }
}
