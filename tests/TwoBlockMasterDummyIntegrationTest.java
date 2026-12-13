import java.util.UUID;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.metal.*;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Real prototype and dummy classes, with only the Minecraft environment stubbed. */
public final class TwoBlockMasterDummyIntegrationTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static NBTTagCompound tag(TwoBlockMachineLink link){NBTTagCompound n=new NBTTagCompound();link.write(n);return n;}
 public static void main(String[] args)throws Exception {
  boolean turret=args[0].equals("turret");int firstDirection=turret?2:0;
  for(int dir=firstDirection;dir<6;dir++){
   World w=new World();Block primary=new Block(),auxiliary=new Block();
   String name="blusunrize.immersiveengineering.common.blocks.metal."+(turret?"TileEntityGunTurretPrototype":"TileEntityTeslaCoil");
   TileEntityIEBase master=(TileEntityIEBase)Class.forName(name).newInstance();TileEntityTwoBlockMachineDummy dummy=new TileEntityTwoBlockMachineDummy();
   TwoBlockMachineLink a=TwoBlockMachineLink.create(new UUID(123,456),turret,false,dir,15,70,0,256);
   TwoBlockMachineLink b=TwoBlockMachineLink.create(new UUID(123,456),turret,true,dir,15,70,0,256);
   TwoBlockMachineLayout.Position p=b.position();master.worldObj=w;master.xCoord=15;master.yCoord=70;master.zCoord=0;
   dummy.worldObj=w;dummy.xCoord=p.x;dummy.yCoord=p.y;dummy.zCoord=p.z;
   w.tile=master;w.below=dummy;w.firstBlock=primary;w.secondBlock=auxiliary;
   check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==null);
   master.readCustomNBT(tag(a),false);dummy.readCustomNBT(tag(b),false);
   check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==dummy);
   check(TwoBlockMachineResolver.partner(w,auxiliary,primary,dummy)==master);
   check(TwoBlockMachineResolver.partner(w,primary,master)==null);
   w.secondBlock=new Block();check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==null);w.secondBlock=auxiliary;
   w.loaded=false;check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==null);w.loaded=true;
   dummy.readCustomNBT(tag(TwoBlockMachineLink.create(new UUID(8,9),turret,true,dir,15,70,0,256)),false);
   check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==null);
   dummy.readCustomNBT(tag(b),false);master.readCustomNBT(new NBTTagCompound(),false);
   check(TwoBlockMachineResolver.partner(w,primary,auxiliary,master)==null);
  }
 }
}
