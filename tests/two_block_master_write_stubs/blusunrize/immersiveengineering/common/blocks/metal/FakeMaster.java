package blusunrize.immersiveengineering.common.blocks.metal;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import net.minecraft.nbt.NBTTagCompound;
public abstract class FakeMaster extends TileEntityIEBase implements TwoBlockMachinePart {
 private final TwoBlockMachineLinkStorage link=new TwoBlockMachineLinkStorage();
 public int stored,extra;public boolean owned;private final boolean turret;
 protected FakeMaster(boolean turret){this.turret=turret;}
 public static Runnable ownerHook;public void setOwner(net.minecraft.entity.player.EntityPlayer p){if(p!=null){owned=true;if(ownerHook!=null)ownerHook.run();}}
 public boolean hasOwner(){return owned;}public boolean isEmptyForRemoval(){return stored==0;}
 public void readCustomNBT(NBTTagCompound n,boolean desc){link.read(n);stored=n.hasKey("stored")?n.getInteger("stored"):0;extra=n.hasKey("extra")?n.getInteger("extra"):0;owned=n.hasKey("owned") && n.getInteger("owned")!=0;}
 public void writeCustomNBT(NBTTagCompound n,boolean desc){link.write(n);n.setInteger("stored",stored);n.setInteger("extra",extra);n.setInteger("owned",owned?1:0);}
 public TwoBlockMachineLink getTwoBlockMachineLink(){return link.get(xCoord,yCoord,zCoord,getWorldObj()==null?256:getWorldObj().getActualHeight(),false,turret?1:0);}
}
