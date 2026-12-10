import blusunrize.immersiveengineering.common.items.ItemEngineersShield;
import blusunrize.immersiveengineering.common.util.network.ShieldMagnetHandler;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public class ShieldMagnetHandlerTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void tick(ShieldMagnetHandler h,EntityPlayer p){h.onTick(new TickEvent.PlayerTickEvent(Side.SERVER,TickEvent.Phase.END,p));}
 public static void main(String[] args){
  ShieldMagnetHandler h=new ShieldMagnetHandler();EntityPlayer p=new EntityPlayer();
  ItemStack shield=new ItemStack(new ItemEngineersShield());shield.setTagCompound(new NBTTagCompound());shield.getTagCompound().setBoolean("magnet",true);
  ItemStack held=new ItemStack(new Object());p.inventory.mainInventory[0]=held;p.inventory.mainInventory[9]=shield;
  ShieldMagnetHandler.request(p.getUniqueID());p.using=true;tick(h,p);check(p.inventory.mainInventory[0]==held && p.inventory.dirty==0);
  p.using=false;ShieldMagnetHandler.request(p.getUniqueID());tick(h,p);check(p.inventory.mainInventory[0]==shield && p.inventory.mainInventory[9]==held && p.inventory.dirty==1);
  check(shield.getTagCompound().getInteger("ieShieldMagnetReturn")==9 && p.inventoryContainer.sent==1);
  ShieldMagnetHandler.request(p.getUniqueID());tick(h,p);check(p.inventory.mainInventory[0]==held && p.inventory.mainInventory[9]==shield);
  ShieldMagnetHandler.request(p.getUniqueID());h.onLogout(new PlayerEvent.PlayerLoggedOutEvent(p));tick(h,p);check(p.inventory.mainInventory[0]==held);
  ShieldMagnetHandler.request(p.getUniqueID());p.inventory.cursor=held;tick(h,p);check(p.inventory.mainInventory[0]==held);
 }
}
