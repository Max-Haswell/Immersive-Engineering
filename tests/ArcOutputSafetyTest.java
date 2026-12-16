import blusunrize.immersiveengineering.common.blocks.metal.ArcOutputSafety;
import net.minecraft.item.ItemStack;
public class ArcOutputSafetyTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  Object type=new Object();ItemStack first=new ItemStack(type,32,0),second=new ItemStack(type,32,0);
  check(ArcOutputSafety.fits(null,first) && ArcOutputSafety.fits(first,second));
  second.tag=1;check(!ArcOutputSafety.compatible(first,second) && !ArcOutputSafety.fits(first,second));
  first.tag=1;check(ArcOutputSafety.fits(first,second));second.stackSize=33;check(!ArcOutputSafety.fits(first,second));
  second.stackSize=0;check(!ArcOutputSafety.fits(null,second));second.stackSize=65;check(!ArcOutputSafety.fits(null,second));
  check(!ArcOutputSafety.valid(null) && !ArcOutputSafety.compatible(first,new ItemStack(new Object())));
 }
}
