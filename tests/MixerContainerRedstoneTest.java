import blusunrize.immersiveengineering.common.blocks.metal.TileEntityMixer;
import blusunrize.immersiveengineering.common.gui.ContainerMixer;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.entity.player.InventoryPlayer;
public class MixerContainerRedstoneTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  TileEntityMixer tile=new TileEntityMixer();EntityPlayer p=new EntityPlayer();ContainerMixer c=new ContainerMixer(new InventoryPlayer(),tile);p.openContainer=c;
  check(c.enchantItem(p,5) && tile.inverted);c.updateProgressBar(4,0);check(!tile.inverted);
  tile.allowed=false;check(!c.enchantItem(p,5));tile.allowed=true;p.openContainer=null;check(!c.enchantItem(p,5));
  final java.util.List<String> updates=new java.util.ArrayList<String>();
  net.minecraft.inventory.ICrafting craft=new net.minecraft.inventory.ICrafting(){public void sendProgressBarUpdate(net.minecraft.inventory.Container cont,int id,int value){updates.add(id+":"+value);}};
  p.openContainer=c;check(c.enchantItem(p,5));c.addCraftingToCrafters(craft);check(updates.contains("4:1"));
 }
}
