import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.gui.ContainerGardenCloche;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
public class GardenClocheContainerTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) {
        TileEntityGardenCloche tile=new TileEntityGardenCloche(); EntityPlayer player=new EntityPlayer();
        ContainerGardenCloche c=new ContainerGardenCloche(new InventoryPlayer(),tile);
        c.inventorySlots.get(0).item=new ItemStack();
        check(c.canInteractWith(player)); check(c.slotClick(0,0,0,player)!=null && c.clicks==1);
        tile.allowed=false; check(!c.canInteractWith(player));
        check(c.slotClick(0,0,0,player)==null && c.clicks==1);
        check(c.transferStackInSlot(player,0)==null && c.merges==0 && c.inventorySlots.get(0).item.stackSize==1);
        tile.allowed=true; check(c.transferStackInSlot(player,0)!=null && c.merges==1);
        check(c.slotClick(0,0,0,null)==null && c.clicks==1);
    }
}
