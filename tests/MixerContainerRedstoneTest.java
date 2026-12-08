import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.entity.player.InventoryPlayer;
public class MixerContainerRedstoneTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  TileEntityMixer tile=new TileEntityMixer();EntityPlayer p=new EntityPlayer();ContainerMixer c=new ContainerMixer(new InventoryPlayer(),tile);p.openContainer=c;
  check(c.enchantItem(p,5) && tile.inverted);c.updateProgressBar(4,0);check(!tile.inverted);
  tile.allowed=false;check(!c.enchantItem(p,5));tile.allowed=true;p.openContainer=null;check(!c.enchantItem(p,5));
  p.openContainer=c;check(c.slotClick(0,0,0,p)!=null && c.clicks==1);
  tile.busy=true;check(c.slotClick(0,0,0,p)==null && c.transferStackInSlot(p,0)==null && c.clicks==1 && c.merges==0);
  tile.busy=false;tile.allowed=false;check(c.slotClick(0,0,0,p)==null && c.transferStackInSlot(p,0)==null);
  tile.allowed=true;p.openContainer=null;check(c.slotClick(0,0,0,p)==null);p.openContainer=c;
  ((net.minecraft.inventory.Slot)c.inventorySlots.get(0)).putStack(new net.minecraft.item.ItemStack());
  check(c.transferStackInSlot(p,0)!=null && c.merges==1);
  final java.util.List<String> updates=new java.util.ArrayList<String>();
  net.minecraft.inventory.ICrafting craft=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container cont,int id,int value){updates.add(id+":"+value);}};
  p.openContainer=c;check(c.enchantItem(p,5));c.addCraftingToCrafters(craft);check(updates.contains("4:1"));
 }
}
