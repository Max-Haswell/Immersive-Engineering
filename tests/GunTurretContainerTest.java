import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.gui.ContainerGunTurretPrototype;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.entity.player.InventoryPlayer;import net.minecraft.item.ItemStack;import net.minecraft.inventory.Slot;
public class GunTurretContainerTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  TileEntityGunTurretPrototype t=new TileEntityGunTurretPrototype();EntityPlayer p=new EntityPlayer();ContainerGunTurretPrototype c=new ContainerGunTurretPrototype(new InventoryPlayer(),t);p.openContainer=c;
  check(c.inventorySlots.size()==38 && c.enchantItem(p,0) && t.enabled && !c.enchantItem(p,3));
  check(c.enchantItem(p,0) && c.enchantItem(p,3) && t.inverted && c.enchantItem(p,1) && c.enchantItem(p,2));
  check(c.enchantItem(p,9) && c.enchantItem(p,10) && c.slotClick(0,0,0,p)!=null);
  Slot src=c.inventorySlots.get(2);src.putStack(new ItemStack());check(c.transferStackInSlot(p,2)==null && c.merges==0);
  src.item.blueprint=true;check(c.transferStackInSlot(p,2)!=null && c.merges==1);
  c.inventorySlots.get(1).putStack(new ItemStack());check(c.transferStackInSlot(p,1)!=null && c.merges==2);
  t.allowed=false;check(!c.enchantItem(p,0) && c.slotClick(0,0,0,p)==null && c.transferStackInSlot(p,1)==null);
  t.allowed=true;p.openContainer=null;check(!c.enchantItem(p,0) && c.slotClick(0,0,0,p)==null);p.openContainer=c;
  check(c.enchantItem(p,0));check(!c.enchantItem(p,4));check(c.enchantItem(p,0) && c.enchantItem(p,4));
  check(c.enchantItem(p,20));for(char ch:"Zombie".toCharArray())check(c.enchantItem(p,ch));check(c.enchantItem(p,21) && t.names.contains("Zombie"));
  check(c.enchantItem(p,20));for(int i=0;i<32;i++)check(c.enchantItem(p,'a'));check(!c.enchantItem(p,'b'));
  c.updateProgressBar(20,6);String zombie="Zombie";for(int i=0;i<zombie.length();i++)c.updateProgressBar(21+i,zombie.charAt(i));check(c.getDisplayTargetName(0).equals("Zombie"));
  String unicode="Зомби 雪 \uD83D\uDC7E";check(c.enchantItem(p,23));for(char ch:unicode.toCharArray())for(int shift=12;shift>=0;shift-=4)check(c.enchantItem(p,32+((ch>>shift)&15)));check(c.enchantItem(p,21) && t.names.contains(unicode));
  check(c.enchantItem(p,23) && c.enchantItem(p,32) && !c.enchantItem(p,21));
  check(c.enchantItem(p,23));for(int i=0;i<32*4;i++)check(c.enchantItem(p,32));check(!c.enchantItem(p,32));
  c.updateProgressBar(20+15*33,unicode.length());for(int i=0;i<unicode.length();i++)c.updateProgressBar(21+15*33+i,(short)unicode.charAt(i));check(c.getDisplayTargetName(15).equals(unicode));
  c.updateProgressBar(20,100);check(c.getDisplayTargetName(0).length()==32);c.updateProgressBar(20,6);
  final java.util.List<String> updates=new java.util.ArrayList<String>();net.minecraft.inventory.ICrafting crafter=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container cont,int id,int n){updates.add(id+":"+n);}};
  t.energy=100;while(t.names.size()<15)t.names.add("filler"+t.names.size());t.names.add(unicode);
  c.addCraftingToCrafters(crafter);check(updates.contains("0:100") && updates.contains("1:14") && updates.contains("4:16") && updates.contains((20+15*33)+":"+unicode.length()));
  c.crafters.add(crafter);updates.clear();c.detectAndSendChanges();updates.clear();t.guiRange=6;c.detectAndSendChanges();check(updates.contains("4:6"));t.guiRange=16;updates.clear();c.addCraftingToCrafters(crafter);
  ContainerGunTurretPrototype receiver=new ContainerGunTurretPrototype(new InventoryPlayer(),new TileEntityGunTurretPrototype());
  for(String update:updates){String[] parts=update.split(":");receiver.updateProgressBar(Integer.parseInt(parts[0]),(short)Integer.parseInt(parts[1]));}
  check(receiver.getDisplayTargetName(15).equals(unicode));
  c.updateProgressBar(2,3);c.updateProgressBar(3,4);check(t.charge==3 && t.cooldown==4);
  c.updateProgressBar(4,6);check(t.guiRange==6);
  c.updateProgressBar(0,200);c.updateProgressBar(1,1);check(t.energy==200 && t.enabled && !t.export && !t.range && !t.inverted);
 }
}
