import blusunrize.immersiveengineering.common.crafting.PortedWireRecipes;
import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
public class PortedWireRecipesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args) {
  Object material=new Object(),coil=new Object();ItemStack base=new ItemStack(material,5,7);
  PortedWireRecipes.registerOres(base);
  String[] names={"wireCopper","wireElectrum","wireAluminum","wireSteel"};
  for(int i=0;i<names.length;i++) {ItemStack s=OreDictionary.getOres(names[i]).get(0);check(s.item==material && s.stackSize==1 && s.damage==19+i);}
  check(base.stackSize==5 && base.damage==7);
  PortedWireRecipes.registerCoils(new ItemStack(coil));
  int[] metas={0,1,2,2,4};check(IERecipes.outputs.size()==5);
  for(int i=0;i<5;i++)check(IERecipes.outputs.get(i).item==coil && IERecipes.outputs.get(i).stackSize==4 && IERecipes.outputs.get(i).damage==metas[i]);
  check(IERecipes.inputs.get(0)[4].equals("wireCopper") && IERecipes.inputs.get(1)[4].equals("wireElectrum"));
  check(IERecipes.inputs.get(2)[0].equals(" I ") && IERecipes.inputs.get(2)[1].equals("ASA") && IERecipes.inputs.get(2)[4].equals("wireSteel") && IERecipes.inputs.get(2)[6].equals("wireAluminum"));
  check(IERecipes.inputs.get(3)[0].equals(" A ") && IERecipes.inputs.get(3)[1].equals("ISI"));
  check(IERecipes.inputs.get(4)[4].equals("wireSteel"));
  PortedWireRecipes.registerCutting(new ItemStack(material));
  String[] plates={"plateCopper","plateElectrum","plateAluminum","plateSteel"};
  for(int i=0;i<4;i++){check(IERecipes.outputs.get(i+5).damage==19+i && IERecipes.outputs.get(i+5).stackSize==1);check(IERecipes.inputs.get(i+5)[0].equals(plates[i]) && IERecipes.inputs.get(i+5)[1].equals("listCutters"));}
 }
}
