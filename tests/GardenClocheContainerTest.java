import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGardenCloche;
import blusunrize.immersiveengineering.common.gui.ContainerGardenCloche;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
public class GardenClocheContainerTest {
    static void check(boolean v) { if(!v) throw new AssertionError(); }
    public static void main(String[] args) {
        TileEntityGardenCloche tile=new TileEntityGardenCloche(); EntityPlayer player=new EntityPlayer();
        ContainerGardenCloche c=new ContainerGardenCloche(new InventoryPlayer(),tile);player.openContainer=c;
        check(c.enchantItem(player,0) && tile.inverted);player.openContainer=null;check(c.slotClick(0,0,0,player)==null && c.transferStackInSlot(player,0)==null);player.openContainer=null;check(!c.enchantItem(player,0));player.openContainer=c;
        tile.allowed=false;check(!c.enchantItem(player,0));tile.allowed=true;tile.modify=false;check(!c.enchantItem(player,0));tile.modify=true;check(c.enchantItem(player,1) && !tile.output);check(!c.enchantItem(player,2));
        c.inventorySlots.get(0).item=new ItemStack();
        check(c.canInteractWith(player)); check(c.slotClick(0,0,0,player)!=null && c.clicks==1);
        tile.allowed=false; check(!c.canInteractWith(player));
        check(c.slotClick(0,0,0,player)==null && c.clicks==1);
        check(c.transferStackInSlot(player,0)==null && c.merges==0 && c.inventorySlots.get(0).item.stackSize==1);
        tile.allowed=true; tile.modify=false;check(c.slotClick(0,0,0,player)==null && c.transferStackInSlot(player,0)==null);
        tile.modify=true;check(c.transferStackInSlot(player,0)!=null && c.merges==1);
        check(c.inventorySlots.get(0).getSlotStackLimit()==1 && c.inventorySlots.get(1).getSlotStackLimit()==1 && c.inventorySlots.get(2).getSlotStackLimit()==64);
        tile.valid[0]=true;tile.valid[1]=false;tile.valid[2]=false;
        ItemStack input=new ItemStack();input.stackSize=4;c.inventorySlots.get(7).putStack(input);
        check(c.transferStackInSlot(player,7)!=null && c.inventorySlots.get(0).item.stackSize==1 && c.inventorySlots.get(7).item.stackSize==3);
        check(c.transferStackInSlot(player,7)==null && c.inventorySlots.get(0).item.stackSize==1 && c.inventorySlots.get(7).item.stackSize==3);
        tile.valid[0]=false;tile.valid[1]=true;check(c.transferStackInSlot(player,7)!=null && c.inventorySlots.get(1).item.stackSize==1 && c.inventorySlots.get(7).item.stackSize==2);
        tile.valid[1]=false;tile.valid[2]=true;check(c.transferStackInSlot(player,7)!=null && c.merges==2 && c.inventorySlots.get(7).item==null);
        final java.util.List<String> updates=new java.util.ArrayList<String>();
        net.minecraft.inventory.ICrafting crafter=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container container,int id,int value){updates.add(id+":"+value);}};
        tile.capacity=10000;tile.fertilizer=9000;c.addCraftingToCrafters(crafter);check(updates.contains("5:1") && updates.contains("6:0"));c.updateProgressBar(6,1);check(tile.output);c.updateProgressBar(5,0);check(!tile.inverted);
        check(updates.indexOf("4:10000")>=0 && updates.indexOf("4:10000")<updates.indexOf("3:9000"));
        c.updateProgressBar(4,10000);c.updateProgressBar(3,9000);check(tile.capacity==10000 && tile.fertilizer==9000);
        c.crafters.add(crafter);c.detectAndSendChanges();updates.clear();tile.capacity=12000;c.detectAndSendChanges();
        check(updates.indexOf("4:12000")>=0 && updates.indexOf("4:12000")<updates.indexOf("3:9000"));
        check(c.slotClick(0,0,0,null)==null && c.clicks==1);
    }
}
