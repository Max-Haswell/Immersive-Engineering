package blusunrize.immersiveengineering.common.util.compat.haswellnexus;
import net.minecraft.item.*;
public class NexusRecyclingMappingTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Item ore=new Item(),metal=new Item(),copper=new Item(),lead=new Item(),ingot=new Item();
  NexusStackMapping mapping=new NexusStackMapping(ore,metal,copper,lead,ingot);
  ItemStack old=new ItemStack(metal,3,0),leadOld=new ItemStack(metal,1,2);
  check(NexusRecyclingSync.output(old)==old);
  NexusRecyclingSync.configure(mapping.restrict(true,false));
  ItemStack mapped=NexusRecyclingSync.output(old);check(mapped.item==ingot && mapped.meta==0 && mapped.stackSize==3 && old.item==metal);
  check(NexusRecyclingSync.output(leadOld)==leadOld);
  ItemStack oldMineral=new ItemStack(ore,2,0),leadMineral=new ItemStack(ore,1,2),nickelMineral=new ItemStack(ore,1,4);
  ItemStack mineral=NexusRecyclingSync.output(oldMineral);
  check(mineral.item==copper && mineral.meta==0 && mineral.stackSize==2 && oldMineral.item==ore);
  check(NexusRecyclingSync.output(leadMineral)==leadMineral && NexusRecyclingSync.output(nickelMineral)==nickelMineral);
  NexusRecyclingSync.configure(mapping);check(NexusRecyclingSync.output(leadMineral).item==lead);
  NexusRecyclingSync.configure(mapping.restrict(true,false));
  old.tagged=true;check(NexusRecyclingSync.output(old)==old);
  ItemStack outside=new ItemStack(metal,1,1);check(NexusRecyclingSync.output(outside)==outside);
  NexusRecyclingSync.configure(null);check(NexusRecyclingSync.output(leadOld)==leadOld);
 }
}
