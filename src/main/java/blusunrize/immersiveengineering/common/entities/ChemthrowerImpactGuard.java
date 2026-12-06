package blusunrize.immersiveengineering.common.entities;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** The built-in water effect modifies the block adjacent to the hit, not just the hit block. */
public final class ChemthrowerImpactGuard
{
    private ChemthrowerImpactGuard() {}
    public static boolean canExtinguish(World world,MovingObjectPosition hit,Protection.Owner owner)
    {
        if(world==null || world.isRemote || hit==null || owner==null || hit.sideHit<0 || hit.sideHit>=6)return false;
        ForgeDirection direction=ForgeDirection.getOrientation(hit.sideHit);
        long x=(long)hit.blockX+direction.offsetX,y=(long)hit.blockY+direction.offsetY,z=(long)hit.blockZ+direction.offsetZ;
        if(x<Integer.MIN_VALUE || x>Integer.MAX_VALUE || z<Integer.MIN_VALUE || z>Integer.MAX_VALUE
                || y<0 || y>=world.getActualHeight() || hit.blockY<0 || hit.blockY>=world.getActualHeight())return false;
        int bx=(int)x,by=(int)y,bz=(int)z;
        if(!world.blockExists(hit.blockX,hit.blockY,hit.blockZ) || !world.blockExists(bx,by,bz)
                || owner.cantBreak(hit.blockX,hit.blockY,hit.blockZ) || owner.cantBreak(bx,by,bz))return false;
        return world.blockExists(hit.blockX,hit.blockY,hit.blockZ) && world.blockExists(bx,by,bz);
    }
}
