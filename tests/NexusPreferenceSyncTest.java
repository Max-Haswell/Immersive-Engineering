import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.api.IEApi;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import net.minecraft.item.*;
public class NexusPreferenceSyncTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  Item ore=new Item(),metal=new Item(),cu=new Item(),pb=new Item(),ingot=new Item(),other=new Item();
  NexusStackMapping m=new NexusStackMapping(ore,metal,cu,pb,ingot);
  IEApi.oreOutputPreference.put("oreCopper",new ItemStack(ore,1,0));IEApi.oreOutputPreference.put("oreLead",new ItemStack(ore,1,2));
  IEApi.oreOutputPreference.put("ingotCopper",new ItemStack(metal,1,0));IEApi.oreOutputPreference.put("ingotLead",new ItemStack(other,1,0));
  IEApi.oreOutputPreference.put("oreTin",new ItemStack(other,1,0));
  check(!m.matchesKey("oreCopper",new ItemStack(ore,1,2)) && !m.matchesKey("ingotCopper",new ItemStack(ore,1,0)));
  check(NexusPreferenceSync.synchronize(null)==0 && ExcavatorHandler.recalculations==0);
  check(NexusPreferenceSync.synchronize(m)==3 && ExcavatorHandler.recalculations==1);
  check(IEApi.oreOutputPreference.get("oreCopper").item==cu && IEApi.oreOutputPreference.get("oreLead").item==pb);
  check(IEApi.oreOutputPreference.get("ingotCopper").item==ingot && IEApi.oreOutputPreference.get("ingotLead").item==other && IEApi.oreOutputPreference.get("oreTin").item==other);
  check(NexusPreferenceSync.synchronize(m)==0 && ExcavatorHandler.recalculations==1);
 }
}
