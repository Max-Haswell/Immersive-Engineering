import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheProgressKey;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public class GardenClocheProgressKeyTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  Item seedItem=new Item(),soilItem=new Item(),fruitItem=new Item();
  ItemStack seed=new ItemStack(seedItem,1,0),soil=new ItemStack(soilItem,1,0),fruit=new ItemStack(fruitItem,2,0);
  NBTTagCompound key=GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false);
  check(key!=null && GardenClocheProgressKey.same(key,key.copy()));
  check(GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0)));
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,200,0)));
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,50)));
  check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,100)==null);
  check(GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0,1)));
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0,100)));
  check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0,1001)==null);
  check(GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0,1,true)));
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false,100,0,1,false)));

  check(GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false)));
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},true)));
  fruit.stackSize=3;check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false)));fruit.stackSize=2;
  seed.damage=1;check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false)));seed.damage=0;
  soil.stackTagCompound=new NBTTagCompound();soil.stackTagCompound.setInteger("kind",3);
  check(!GardenClocheProgressKey.same(key,GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false)));soil.stackTagCompound=null;
  check(GardenClocheProgressKey.create(null,soil,new ItemStack[]{fruit},false)==null);
  check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{},false)==null);
  check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{null},false)==null);
  check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit,fruit,fruit,fruit,fruit},false)==null);
  seed.stackSize=0;check(GardenClocheProgressKey.create(seed,soil,new ItemStack[]{fruit},false)==null);
 }
}
