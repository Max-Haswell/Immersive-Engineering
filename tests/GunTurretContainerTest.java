import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.gui.ContainerGunTurretPrototype;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.entity.player.InventoryPlayer;import net.minecraft.item.ItemStack;import net.minecraft.inventory.Slot;
public class GunTurretContainerTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  TileEntityGunTurretPrototype t=new TileEntityGunTurretPrototype();EntityPlayer p=new EntityPlayer();ContainerGunTurretPrototype c=new ContainerGunTurretPrototype(new InventoryPlayer(),t);p.openContainer=c;
  check(c.inventorySlots.size()==38 && c.enchantItem(p,0) && t.enabled && !c.enchantItem(p,3));
  check(c.enchantItem(p,0) && c.enchantItem(p,3) && t.inverted && c.enchantItem(p,1) && c.enchantItem(p,2));
  check(c.enchantItem(p,9)==false && c.slotClick(0,0,0,p)!=null);
  Slot src=c.inventorySlots.get(2);src.putStack(new ItemStack());check(c.transferStackInSlot(p,2)==null && c.merges==0);
  src.item.blueprint=true;check(c.transferStackInSlot(p,2)!=null && c.merges==1);
  c.inventorySlots.get(1).putStack(new ItemStack());check(c.transferStackInSlot(p,1)!=null && c.merges==2);
  t.allowed=false;check(!c.enchantItem(p,0) && c.slotClick(0,0,0,p)==null && c.transferStackInSlot(p,1)==null);
  t.allowed=true;p.openContainer=null;check(!c.enchantItem(p,0) && c.slotClick(0,0,0,p)==null);p.openContainer=c;
  final java.util.List<String> updates=new java.util.ArrayList<String>();net.minecraft.inventory.ICrafting crafter=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container cont,int id,int n){updates.add(id+":"+n);}};
  t.energy=100;c.addCraftingToCrafters(crafter);check(updates.contains("0:100") && updates.contains("1:14"));
  c.updateProgressBar(0,200);c.updateProgressBar(1,1);check(t.energy==200 && t.enabled && !t.export && !t.range && !t.inverted);
 }
}
