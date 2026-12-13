import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLink;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachinePart;
import net.minecraft.nbt.NBTTagCompound;

public final class TwoBlockMasterLinkTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static NBTTagCompound data(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 public static void main(String[] args)throws Exception {
  boolean turret=args[0].equals("turret");
  String name="blusunrize.immersiveengineering.common.blocks.metal."+(turret?"TileEntityGunTurretPrototype":"TileEntityTeslaCoil");
  TileEntityIEBase tile=(TileEntityIEBase)Class.forName(name).newInstance();TwoBlockMachinePart part=(TwoBlockMachinePart)tile;
  tile.xCoord=15;tile.yCoord=70;tile.zCoord=0;UUID id=new UUID(11,22);
  TwoBlockMachineLink link=TwoBlockMachineLink.create(id,turret,false,2,15,70,0,256);
  tile.readCustomNBT(new NBTTagCompound(),false);check(part.getTwoBlockMachineLink()==null);
  java.lang.reflect.Method hasData=tile.getClass().getMethod("hasTwoBlockMachineData");check(!(Boolean)hasData.invoke(tile));
  NBTTagCompound legacy=new NBTTagCompound();tile.writeCustomNBT(legacy,false);check(!legacy.hasKey("IETwoBlockLink"));
  NBTTagCompound input=data(link);tile.readCustomNBT(input,false);check(part.getTwoBlockMachineLink().samePart(link));check((Boolean)hasData.invoke(tile));
  input.getCompoundTag("IETwoBlockLink").setInteger("version",99);check(part.getTwoBlockMachineLink().samePart(link));
  NBTTagCompound saved=new NBTTagCompound();tile.writeCustomNBT(saved,false);check(saved.getCompoundTag("IETwoBlockLink").getInteger("version")==1);
  saved.getCompoundTag("IETwoBlockLink").setInteger("version",99);check(part.getTwoBlockMachineLink().samePart(link));
  NBTTagCompound packet=new NBTTagCompound();tile.writeCustomNBT(packet,true);
  TileEntityIEBase client=(TileEntityIEBase)Class.forName(name).newInstance();client.xCoord=15;client.yCoord=70;client.zCoord=0;
  client.readCustomNBT(packet,true);check(((TwoBlockMachinePart)client).getTwoBlockMachineLink().samePart(link));
  tile.xCoord++;check(part.getTwoBlockMachineLink()==null);tile.xCoord--;
  tile.readCustomNBT(data(TwoBlockMachineLink.create(id,!turret,false,2,15,70,0,256)),true);check(part.getTwoBlockMachineLink()==null);
  tile.readCustomNBT(data(TwoBlockMachineLink.create(id,turret,true,2,15,70,0,256)),true);check(part.getTwoBlockMachineLink()==null);
  NBTTagCompound unknown=data(link);unknown.getCompoundTag("IETwoBlockLink").setInteger("version",42);unknown.getCompoundTag("IETwoBlockLink").setInteger("future",123);
  tile.readCustomNBT(unknown,false);check(part.getTwoBlockMachineLink()==null && (Boolean)hasData.invoke(tile));
  NBTTagCompound kept=new NBTTagCompound();tile.writeCustomNBT(kept,false);check(kept.getCompoundTag("IETwoBlockLink").getInteger("version")==42 && kept.getCompoundTag("IETwoBlockLink").getInteger("future")==123);
  NBTTagCompound invalid=new NBTTagCompound();invalid.setInteger("IETwoBlockLink",7);tile.readCustomNBT(invalid,false);check(part.getTwoBlockMachineLink()==null && (Boolean)hasData.invoke(tile));
  NBTTagCompound copy=new NBTTagCompound();tile.writeCustomNBT(copy,false);check(copy.getInteger("IETwoBlockLink")==7);
  tile.readCustomNBT(new NBTTagCompound(),true);check(part.getTwoBlockMachineLink()==null && !(Boolean)hasData.invoke(tile));
 }
}
