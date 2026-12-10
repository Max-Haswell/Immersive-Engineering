import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import blusunrize.immersiveengineering.common.gui.ContainerAutoWorkbench;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
public class AutoWorkbenchContainerTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  TileEntityAutoWorkbench tile=new TileEntityAutoWorkbench();EntityPlayer player=new EntityPlayer();
  ContainerAutoWorkbench gui=new ContainerAutoWorkbench(new InventoryPlayer(),tile);player.openContainer=gui;
  Slot source=(Slot)gui.inventorySlots.get(18), blueprint=(Slot)gui.inventorySlots.get(0);
  ItemStack many=new ItemStack();many.stackSize=4;many.blueprint=true;source.putStack(many);
  tile.allowed=false;check(gui.slotClick(0,0,0,player)==null && gui.clicks==0);
  check(gui.transferStackInSlot(player,18)==null && source.item.stackSize==4 && blueprint.item==null);
  tile.allowed=true;tile.modify=false;check(gui.slotClick(0,0,0,player)==null && gui.clicks==0);
  check(gui.transferStackInSlot(player,18)==null && source.item.stackSize==4);
  tile.modify=true;check(gui.slotClick(0,0,0,player)!=null && gui.clicks==1);
  ItemStack moved=gui.transferStackInSlot(player,18);
  check(moved!=null && moved.stackSize==4 && blueprint.item.stackSize==1 && source.item.stackSize==3 && gui.merges==0);
  check(gui.transferStackInSlot(player,18)==null && blueprint.item.stackSize==1 && source.item.stackSize==3);
  final int[] sync={-1,0};net.minecraft.inventory.ICrafting watcher=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container c,int id,int value){if(id==5){sync[0]=value;sync[1]++;}}};
  gui.crafters.add(watcher);gui.addCraftingToCrafters(watcher);check(sync[0]==1);
  check(gui.enchantItem(player,6) && !tile.output);gui.detectAndSendChanges();check(sync[0]==0);int sends=sync[1];gui.detectAndSendChanges();check(sync[1]==sends);
  gui.updateProgressBar(5,1);check(tile.output);
  check(gui.enchantItem(player,5) && tile.export);gui.updateProgressBar(4,0);check(!tile.export);
  check(gui.enchantItem(player,4) && tile.inverted);gui.updateProgressBar(3,0);check(!tile.inverted);
  tile.allowed=false;check(!gui.enchantItem(player,4));tile.allowed=true;tile.modify=false;check(!gui.enchantItem(player,4));tile.modify=true;
  player.openContainer=null;check(gui.slotClick(0,0,0,player)==null && gui.transferStackInSlot(player,0)==null);player.openContainer=null;check(!gui.enchantItem(player,0) && !gui.enchantItem(player,4));
 }
}
