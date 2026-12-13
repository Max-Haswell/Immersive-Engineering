package blusunrize.immersiveengineering.common.blocks.metal;

import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Server-only preliminary check; never places, replaces, consumes or reserves anything. */
public final class TwoBlockPlacementPreflight
{
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<Boolean>();
    private final World world;
    private final EntityPlayer player;
    private final ItemStack held,snapshot;
    private final TwoBlockMachineLayout.Position[] positions;
    private final int slot,side;
    private final boolean creative;
    private TwoBlockPlacementPreflight(World world,EntityPlayer player,ItemStack held,
            ItemStack snapshot,TwoBlockMachineLayout layout,int side)
    {
        this.world=world;this.player=player;this.held=held;this.snapshot=snapshot;
        this.slot=player.inventory.currentItem;this.side=side;this.creative=player.capabilities.isCreativeMode;
        this.positions=new TwoBlockMachineLayout.Position[]{layout.base(),layout.dummy()};
    }
    private boolean valid()
    {
        if(world.isRemote || player.worldObj!=world || player.isDead || player.capabilities.isCreativeMode!=creative || slot<0 || slot>=9 || player.inventory.currentItem!=slot
                || held.stackSize<=0 || player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot))return false;
        int height=world.getActualHeight();
        for(TwoBlockMachineLayout.Position p:positions)
            if(p.y<0 || p.y>=height || !(player.getDistanceSq(p.x+.5,p.y+.5,p.z+.5)<=64)
                    || !world.blockExists(p.x,p.y,p.z) || world.getBlock(p.x,p.y,p.z)!=Blocks.air
                    || world.getBlockMetadata(p.x,p.y,p.z)!=0 || world.getTileEntity(p.x,p.y,p.z)!=null)return false;
        return true;
    }
    private boolean permitted(TwoBlockMachineLayout.Position p)
    {
        if(!player.canPlayerEdit(p.x,p.y,p.z,side,held) || !valid())return false;
        if(Protection.cantBreak(player,p.x,p.y,p.z) || !valid())return false;
        if(Protection.cantInteract(player,held,p.x,p.y,p.z,side) || !valid())return false;
        return player.canPlayerEdit(p.x,p.y,p.z,side,held) && valid();
    }
    /**
     * Callers must repeat every check during the actual transaction. Success is not
     * a reservation, does not guarantee later permissions and must not consume an item.
     */
    public static boolean canPlace(World world,EntityPlayer player,ItemStack stack,TwoBlockMachineLayout layout,int side)
    {
        if(world==null || player==null || stack==null || layout==null || side<0 || side>=6 || Boolean.TRUE.equals(ACTIVE.get()))return false;
        ACTIVE.set(Boolean.TRUE);
        try
        {
            if(world.isRemote || player.worldObj!=world || player.isDead || stack.getItem()==null || stack.stackSize<=0 || player.getHeldItem()!=stack)return false;
            TwoBlockPlacementPreflight check=new TwoBlockPlacementPreflight(world,player,stack,stack.copy(),layout,side);
            if(!check.valid())return false;
            for(TwoBlockMachineLayout.Position p:check.positions)
            {
                AxisAlignedBB area=AxisAlignedBB.getBoundingBox(p.x,p.y,p.z,(double)p.x+1,(double)p.y+1,(double)p.z+1);
                if(!world.checkNoEntityCollision(area) || !check.valid() || !check.permitted(p))return false;
            }
            // Both cells are face-adjacent, so their union is exactly one cuboid.
            // A single final query checks both after all permission callbacks, rather
            // than allowing the second callback to invalidate the first collision test.
            TwoBlockMachineLayout.Position a=check.positions[0],b=check.positions[1];
            AxisAlignedBB occupied=AxisAlignedBB.getBoundingBox(
                    Math.min(a.x,b.x),Math.min(a.y,b.y),Math.min(a.z,b.z),
                    (double)Math.max(a.x,b.x)+1,(double)Math.max(a.y,b.y)+1,(double)Math.max(a.z,b.z)+1);
            return world.checkNoEntityCollision(occupied) && check.valid();
        }
        catch(RuntimeException failure) { return false; }
        finally { ACTIVE.remove(); }
    }
}
