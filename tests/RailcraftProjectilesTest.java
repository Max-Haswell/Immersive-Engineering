import net.minecraft.item.*;import cpw.mods.fml.common.registry.GameRegistry;
import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import blusunrize.immersiveengineering.common.util.compat.RailcraftProjectiles;
public class RailcraftProjectilesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]args){
  check(RailcraftProjectiles.register()==0 && !RailcraftProjectiles.hasAny());
  Item rebar=new Item();GameRegistry.rebar=rebar;check(RailcraftProjectiles.register()==1 && RailcraftProjectiles.hasAny());
  check(RailgunHandler.getProjectileProperties(new ItemStack(rebar,1,0)).colourMap.length==25);
  Item rail=new Item();GameRegistry.rail=rail;check(RailcraftProjectiles.register()==5 && RailcraftProjectiles.register()==0);
  int[] metas={0,1,3,4,5};double[] damage={7,6,7,8,7},gravity={1.25,1.375,1,1.375,1};
  for(int i=0;i<metas.length;i++){
   RailgunHandler.RailgunProjectileProperties p=RailgunHandler.getProjectileProperties(new ItemStack(rail,1,metas[i]));
   check(p!=null && p.damage==damage[i] && p.gravity==gravity[i] && p.colourMap.length>0);
  }
  check(RailgunHandler.getProjectileProperties(new ItemStack(rail,1,2))==null);
  RailgunHandler.projectilePropertyMap.clear();RailgunHandler.registerProjectileProperties(new ItemStack(rail,1,0),99,2);
  check(RailcraftProjectiles.register()==5 && RailgunHandler.getProjectileProperties(new ItemStack(rail,1,0)).damage==99);
 }
}
