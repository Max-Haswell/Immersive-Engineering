import blusunrize.immersiveengineering.common.util.compat.EnderIOHelper;
import blusunrize.immersiveengineering.common.IERecipes;
import blusunrize.immersiveengineering.api.ApiUtils;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
public class EnderIOCompatTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  EnderIOHelper h=new EnderIOHelper();h.postInit();check(blusunrize.immersiveengineering.common.util.compat.EnderIOArcRecipes.calls==1);check(blusunrize.immersiveengineering.common.util.compat.EnderIOLateAlloys.calls==1);h.init();
  check(!IERecipes.names.contains("ingotPhasedGold") && !IERecipes.names.contains("ingotPhasedIron"));
  int i=IERecipes.names.indexOf("ingotSoularium");check(i>=0);Object[] r=IERecipes.args.get(i);
  check(r[1].equals("Gold") && (Integer)r[2]==200 && (Integer)r[3]==512 && ((Object[])r[4])[0]==Blocks.soul_sand);
  IERecipes.names.clear();IERecipes.args.clear();GameRegistry.powder=new Item();h.init();
  check(IERecipes.names.contains("ingotPhasedGold") && IERecipes.names.contains("ingotPhasedIron"));
  IERecipes.names.clear();IERecipes.args.clear();GameRegistry.powder=null;ApiUtils.existing=true;h.init();
  check(IERecipes.names.contains("ingotPhasedGold") && IERecipes.names.contains("ingotPhasedIron"));
 }
}
