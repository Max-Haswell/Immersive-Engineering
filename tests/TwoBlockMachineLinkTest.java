import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLink;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLayout;

public final class TwoBlockMachineLinkTest {
 static void check(boolean condition){if(!condition)throw new AssertionError();}
 static TwoBlockMachineLink.ReadResult read(NBTTagCompound n,int x,int y,int z){return TwoBlockMachineLink.read(n,x,y,z,256);}
 static NBTTagCompound saved(TwoBlockMachineLink a){NBTTagCompound n=new NBTTagCompound();n.setInteger("unrelated",12);a.write(n);return n;}
 public static void main(String[] args){
  UUID id=new UUID(123,456);NBTTagCompound legacy=new NBTTagCompound();
  check(read(legacy,0,0,0).state==TwoBlockMachineLink.State.LEGACY);
  check(TwoBlockMachineLink.read(null,0,0,0,256).state==TwoBlockMachineLink.State.INVALID);
  for(int kind=0;kind<2;kind++)for(int dir=kind==1?2:0;dir<6;dir++){
   TwoBlockMachineLink a=TwoBlockMachineLink.create(id,kind==1,false,dir,15,60,-1,256);
   TwoBlockMachineLink b=TwoBlockMachineLink.create(id,kind==1,true,dir,15,60,-1,256);
   check(a!=null && b!=null && a.matchesPartner(b) && b.matchesPartner(a) && !a.matchesPartner(a));
   NBTTagCompound na=saved(a),nb=saved(b);TwoBlockMachineLayout.Position d=b.position();
   check(na.getInteger("unrelated")==12);
   TwoBlockMachineLink.ReadResult ra=read(na,15,60,-1),rb=read(nb,d.x,d.y,d.z);
   check(ra.state==TwoBlockMachineLink.State.LINKED && rb.state==TwoBlockMachineLink.State.LINKED && ra.link.matchesPartner(rb.link));
   check(read(nb,15,60,-1).state==TwoBlockMachineLink.State.INVALID);
   check(!a.matchesPartner(TwoBlockMachineLink.create(new UUID(123,457),kind==1,true,dir,15,60,-1,256)));
   check(!a.matchesPartner(TwoBlockMachineLink.create(id,kind==1,true,dir,14,60,-1,256)));
  }
  check(TwoBlockMachineLink.create(new UUID(0,0),false,false,0,0,10,0,256)==null);
  check(TwoBlockMachineLink.create(id,true,false,0,0,10,0,256)==null);
  check(TwoBlockMachineLink.create(id,false,false,5,Integer.MAX_VALUE,10,0,256)==null);
  check(TwoBlockMachineLink.create(id,true,false,2,0,255,0,256)==null);
  TwoBlockMachineLink base=TwoBlockMachineLink.create(id,true,false,2,0,10,0,256);
  NBTTagCompound wrongRoot=new NBTTagCompound();wrongRoot.setInteger("IETwoBlockLink",1);
  check(read(wrongRoot,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  String[] fields={"version","kind","part","facing","x","y","z","idMost","idLeast"};
  for(String field:fields){NBTTagCompound n=saved(base);n.getCompoundTag("IETwoBlockLink").removeTag(field);check(read(n,0,10,0).state==TwoBlockMachineLink.State.INVALID);}
  NBTTagCompound badVersion=saved(base);badVersion.getCompoundTag("IETwoBlockLink").setInteger("version",2);check(read(badVersion,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  NBTTagCompound badType=saved(base);badType.getCompoundTag("IETwoBlockLink").setLong("part",0);check(read(badType,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  NBTTagCompound badPart=saved(base);badPart.getCompoundTag("IETwoBlockLink").setInteger("part",2);check(read(badPart,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  NBTTagCompound badKind=saved(base);badKind.getCompoundTag("IETwoBlockLink").setInteger("kind",-1);check(read(badKind,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  NBTTagCompound badFacing=saved(base);badFacing.getCompoundTag("IETwoBlockLink").setInteger("facing",0);check(read(badFacing,0,10,0).state==TwoBlockMachineLink.State.INVALID);
  NBTTagCompound zeroHeight=saved(base);check(TwoBlockMachineLink.read(zeroHeight,0,10,0,0).state==TwoBlockMachineLink.State.INVALID);
  check(!base.matchesPartner(TwoBlockMachineLink.create(id,false,true,2,0,10,0,256)));
  check(!base.matchesPartner(TwoBlockMachineLink.create(id,true,true,3,0,10,0,256)));
  NBTTagCompound nil=saved(base);nil.getCompoundTag("IETwoBlockLink").setLong("idMost",0);nil.getCompoundTag("IETwoBlockLink").setLong("idLeast",0);check(read(nil,0,10,0).state==TwoBlockMachineLink.State.INVALID);
 }
}
