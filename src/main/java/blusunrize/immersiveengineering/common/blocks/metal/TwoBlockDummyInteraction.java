package blusunrize.immersiveengineering.common.blocks.metal;

import blusunrize.immersiveengineering.common.IEContent;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Player interaction through the auxiliary part; never loads a missing partner. */
final class TwoBlockDummyInteraction
{
    private TwoBlockDummyInteraction() {}
    static boolean activate(World world,BlockTwoBlockMachineDummy dummy,int x,int y,int z,EntityPlayer player,
                            int side,float hx,float hy,float hz)
    {
        if(world==null || player==null || side<0 || side>=6 || !TwoBlockTransactionGuard.enter())return false;
        boolean dispatched=false;
        try
        {
            if(player.worldObj!=world || player.isDead || player.inventory.currentItem<0 || player.inventory.currentItem>=9
                    || y<0 || y>=world.getActualHeight() || !world.blockExists(x,y,z)
                    || world.getBlock(x,y,z)!=dummy)return false;
            TileEntity part=world.getTileEntity(x,y,z);
            if(!(part instanceof TileEntityTwoBlockMachineDummy))return false;
            TwoBlockMachineLink link=((TileEntityTwoBlockMachineDummy)part).getTwoBlockMachineLink();
            if(link==null || !link.isDummy())return false;
            Block base=link.isTurret()?IEContent.blockGunTurretPrototype:IEContent.blockTeslaCoilPrototype;
            if(base==null)return false;
            TileEntity master=TwoBlockMachineResolver.partner(world,dummy,base,part);
            if(master==null)return false;
            int slot=player.inventory.currentItem;boolean creative=player.capabilities.isCreativeMode;
            ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
            TwoBlockMachineLayout.Position p=link.partnerPosition();
            if(!valid(world,dummy,base,part,master,link,player,held,snapshot,slot,creative))return false;
            if(!world.isRemote)
            {
                int[] xs={x,p.x},ys={y,p.y},zs={z,p.z};
                for(int i=0;i<2;i++)
                {
                    if(!player.canPlayerEdit(xs[i],ys[i],zs[i],side,held)
                            || !valid(world,dummy,base,part,master,link,player,held,snapshot,slot,creative))return false;
                    if(Protection.cantInteract(player,held,xs[i],ys[i],zs[i],side)
                            || !valid(world,dummy,base,part,master,link,player,held,snapshot,slot,creative))return false;
                }
            }
            dispatched=true;
            return base.onBlockActivated(world,p.x,p.y,p.z,player,side,hx,hy,hz);
        }
        catch(RuntimeException failure){return dispatched;}
        finally {TwoBlockTransactionGuard.exit();}
    }
    private static boolean valid(World world,Block dummy,Block base,TileEntity part,TileEntity master,TwoBlockMachineLink link,
                                 EntityPlayer player,ItemStack held,ItemStack snapshot,int slot,boolean creative)
    {
        TwoBlockMachineLayout.Position a=link.position(),b=link.partnerPosition();
        return player.worldObj==world && !player.isDead && player.inventory.currentItem==slot
                && player.capabilities.isCreativeMode==creative && player.getHeldItem()==held
                && (held==null || held.stackSize>0) && ItemStack.areItemStacksEqual(held,snapshot)
                && player.getDistanceSq(a.x+.5,a.y+.5,a.z+.5)<=64
                && player.getDistanceSq(b.x+.5,b.y+.5,b.z+.5)<=64
                && TwoBlockMachineResolver.partner(world,dummy,base,part)==master;
    }
}
