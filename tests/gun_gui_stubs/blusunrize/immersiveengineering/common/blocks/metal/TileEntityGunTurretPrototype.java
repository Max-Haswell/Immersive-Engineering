package blusunrize.immersiveengineering.common.blocks.metal;
import net.minecraft.entity.player.EntityPlayer;import net.minecraft.item.ItemStack;
public class TileEntityGunTurretPrototype {
 public boolean allowed=true,enabled,export,range,inverted;public int energy;
 public boolean canAccessGui(EntityPlayer p){return allowed && p!=null;}
 public boolean isItemValidForSlot(int i,ItemStack s){return i==0 && s!=null && s.blueprint;}
 public boolean toggleEnabled(EntityPlayer p,Object container){return p.openContainer==container && toggleEnabled(p);}
 public boolean toggleExport(EntityPlayer p,Object container){return p.openContainer==container && toggleExport(p);}
 public boolean toggleRange(EntityPlayer p,Object container){return p.openContainer==container && toggleRange(p);}
 public boolean toggleRedstoneInverted(EntityPlayer p,Object container){return p.openContainer==container && toggleRedstoneInverted(p);}
 public boolean toggleAutoOutput(EntityPlayer p,Object container){return p.openContainer==container && toggleAutoOutput(p);}
 public boolean toggleEnabled(EntityPlayer p){if(!canAccessGui(p))return false;enabled=!enabled;return true;}
 public boolean toggleExport(EntityPlayer p){if(!canAccessGui(p))return false;export=!export;return true;}
 public boolean toggleRange(EntityPlayer p){if(!canAccessGui(p))return false;range=!range;return true;}
 public boolean toggleRedstoneInverted(EntityPlayer p){if(!canAccessGui(p) || enabled)return false;inverted=!inverted;return true;}
 public final java.util.List<String> names=new java.util.ArrayList<String>(); public boolean whitelist;
 public String[] getTargetNames(){return names.toArray(new String[names.size()]);}
 public boolean toggleAttackNeutrals(EntityPlayer p,Object container){return canAccessGui(p)&&!enabled&&p.openContainer==container;}
 public boolean toggleAttackAnimals(EntityPlayer p,Object container){return canAccessGui(p)&&!enabled&&p.openContainer==container;}
 public boolean toggleWhitelist(EntityPlayer p,Object container){if(!canAccessGui(p)||enabled||p.openContainer!=container)return false;whitelist=!whitelist;return true;}
 public boolean editTargetName(EntityPlayer p,String name,boolean add,Object container){if(!canAccessGui(p)||enabled||p.openContainer!=container||name.length()==0)return false;if(add){names.add(name);return true;}return names.remove(name);}
 public boolean toggleAutoOutput(EntityPlayer p){return canAccessGui(p);}
 public int guiRange=16;public int getGuiRange(){return guiRange;}public void setClientGuiRange(int n){guiRange=n;}
 public int charge,cooldown;public int getGuiCharge(){return charge;}public int getGuiCooldown(){return cooldown;}public void setClientGuiCharge(int n){charge=n;}public void setClientGuiCooldown(int n){cooldown=n;}
 public int getGuiEnergy(){return energy;}public int getGuiFlags(){return (enabled?1:0)|(export?2:0)|(range?4:0)|(inverted?8:0);}
 public void setClientGuiEnergy(int n){energy=n;}public void setClientGuiFlags(int n){enabled=(n&1)!=0;export=(n&2)!=0;range=(n&4)!=0;inverted=(n&8)!=0;}
}
