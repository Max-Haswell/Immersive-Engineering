import java.util.*;import net.minecraft.item.*;import net.minecraftforge.oredict.OreDictionary;import blusunrize.immersiveengineering.api.tool.RailgunHandler;import blusunrize.immersiveengineering.common.util.compat.TConstructProjectiles;
public class TConstructProjectilesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static ItemStack add(String n){ItemStack s=new ItemStack(new Item(),1,0);OreDictionary.ores.put(n,new ArrayList<ItemStack>(Arrays.asList(s)));return s;}
 public static void main(String[]args){
  check(TConstructProjectiles.register()==0);ItemStack iron=add("rodIron"),steel=add("rodSteel"),altIron=add("ironRod"),altSteel=add("steelRod");
  check(TConstructProjectiles.register()==4 && TConstructProjectiles.register()==0);
  for(ItemStack s:new ItemStack[]{iron,altIron})check(RailgunHandler.getProjectileProperties(s).damage==7 && RailgunHandler.getProjectileProperties(s).gravity==1.25);
  for(ItemStack s:new ItemStack[]{steel,altSteel})check(RailgunHandler.getProjectileProperties(s).damage==9 && RailgunHandler.getProjectileProperties(s).colourMap[0].length==6);
  RailgunHandler.projectilePropertyMap.clear();RailgunHandler.registerProjectileProperties(steel,99,2);
  check(TConstructProjectiles.register()==3 && RailgunHandler.getProjectileProperties(steel).damage==99);
  RailgunHandler.projectilePropertyMap.clear();OreDictionary.getOres("ironRod").add(null);
  check(TConstructProjectiles.register()==3 && RailgunHandler.getProjectileProperties(altIron)==null);
 }
}
