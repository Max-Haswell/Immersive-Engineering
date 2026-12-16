import blusunrize.immersiveengineering.common.crafting.PortedEngineeringRecipes;
import blusunrize.immersiveengineering.common.IERecipes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
public class PortedEngineeringRecipesTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void recipe(int i,Object item,int count,int meta){ItemStack s=IERecipes.outputs.get(i);check(s.item==item && s.stackSize==count && s.damage==meta);}
 public static void main(String[] args){
  Object material=new Object(),deco=new Object(),upgrade=new Object();
  ItemStack base=new ItemStack(deco,5,7);PortedEngineeringRecipes.registerScaffoldingOres(base);
  check(base.stackSize==5 && base.damage==7);
  check(OreDictionary.getOres("scaffoldingSteel").size()==2 && OreDictionary.getOres("scaffoldingAluminum").size()==2);
  check(OreDictionary.getOres("scaffoldingSteel").get(1).damage==11 && OreDictionary.getOres("scaffoldingAluminum").get(1).damage==14);
  ItemStack source=new ItemStack(material,5,7);PortedEngineeringRecipes.registerMaterialOres(source);
  check(source.stackSize==5 && source.damage==7);
  check(OreDictionary.getOres("stickTreatedWood").get(0).damage==0 && OreDictionary.getOres("fiberHemp").get(0).damage==3);
  check(OreDictionary.getOres("woodenGrip").get(0).damage==9);
  check(OreDictionary.getOres("componentIron").get(0).damage==11 && OreDictionary.getOres("componentSteel").get(0).damage==12);
  PortedEngineeringRecipes.registerMaterialAlternatives(source);
  check(IERecipes.outputs.size()==7);
  recipe(0,Items.string,1,0);recipe(1,material,1,4);recipe(2,material,1,1);recipe(3,material,1,2);
  recipe(4,material,1,9);recipe(5,material,1,7);recipe(6,material,1,8);
  check(IERecipes.inputs.get(0)[0].equals("fiberHemp") && IERecipes.inputs.get(5)[2].equals("stickSteel"));
  check(IERecipes.inputs.get(6)[6].equals("componentIron"));
  IERecipes.outputs.clear();IERecipes.inputs.clear();
  Object skyhook=new Object();PortedEngineeringRecipes.registerComponentAlternatives(base,new ItemStack(skyhook));
  check(IERecipes.outputs.size()==4);recipe(0,deco,2,7);recipe(1,deco,2,5);recipe(2,deco,3,2);recipe(3,skyhook,1,0);
  check(IERecipes.inputs.get(0)[8].equals("componentIron") && IERecipes.inputs.get(1)[8].equals("componentSteel"));
  check(IERecipes.inputs.get(2)[6].equals("plateIron") && IERecipes.inputs.get(3)[8].equals("woodenGrip"));
  IERecipes.outputs.clear();IERecipes.inputs.clear();
  Object woodDeco=new Object(),woodDevice=new Object();
  ItemStack woodBase=new ItemStack(woodDeco,5,7),deviceBase=new ItemStack(woodDevice,3,4);
  PortedEngineeringRecipes.registerTreatedFenceOre(woodBase);
  ItemStack fence=OreDictionary.getOres("fenceTreatedWood").get(0);
  check(fence.item==woodDeco && fence.stackSize==1 && fence.damage==1 && woodBase.stackSize==5 && woodBase.damage==7);
  PortedEngineeringRecipes.registerWoodenAlternatives(source,woodBase,deviceBase);
  check(IERecipes.outputs.size()==7);
  recipe(0,woodDeco,3,1);recipe(1,woodDeco,6,5);recipe(2,woodDeco,4,6);
  recipe(3,woodDevice,1,0);recipe(4,woodDevice,1,5);recipe(5,woodDevice,1,1);recipe(6,woodDevice,1,2);
  check(IERecipes.inputs.get(0)[0].equals("WSW") && IERecipes.inputs.get(0)[5].equals("stickTreatedWood"));
  check(IERecipes.inputs.get(1)[2].equals("S S") && IERecipes.inputs.get(1)[6].equals("stickTreatedWood"));
  check(IERecipes.inputs.get(2)[1].equals("WS") && IERecipes.inputs.get(2)[5].equals("stickTreatedWood"));
  check(IERecipes.inputs.get(3)[4].equals("fenceTreatedWood") && IERecipes.inputs.get(3)[6].equals("bricksStone"));
  check(IERecipes.inputs.get(4)[3].equals("plankTreatedWood") && IERecipes.inputs.get(4)[7].equals("fenceTreatedWood"));
  ItemStack wheel=(ItemStack)IERecipes.inputs.get(5)[4],blade=(ItemStack)IERecipes.inputs.get(6)[4];
  check(wheel.item==material && wheel.damage==1 && blade.item==material && blade.damage==2);
  check(IERecipes.inputs.get(5)[6].equals("ingotSteel") && IERecipes.inputs.get(6)[6].equals("ingotIron"));
  check(source.stackSize==5 && source.damage==7 && deviceBase.stackSize==3 && deviceBase.damage==4);
  IERecipes.outputs.clear();IERecipes.inputs.clear();
  PortedEngineeringRecipes.register(new ItemStack(material),base,new ItemStack(upgrade));
  check(IERecipes.outputs.size()==10);
  recipe(0,material,1,11);recipe(1,material,1,12);recipe(2,deco,3,0);recipe(3,deco,6,1);recipe(4,deco,4,3);
  recipe(5,deco,3,12);recipe(6,deco,6,13);recipe(7,deco,4,15);recipe(8,upgrade,1,6);recipe(9,Items.gunpowder,4,0);
  check(IERecipes.inputs.get(0)[4].equals("plateIron") && IERecipes.inputs.get(1)[4].equals("plateSteel"));
  check(IERecipes.inputs.get(4)[4].equals("scaffoldingSteel") && IERecipes.inputs.get(7)[4].equals("scaffoldingAluminum"));
  check(IERecipes.inputs.get(8)[3].equals("electronTube") && IERecipes.inputs.get(8)[7].equals("wireCopper"));
  check(IERecipes.inputs.get(9).length==6 && IERecipes.inputs.get(9)[5].equals("charcoal"));
  IERecipes.outputs.clear();IERecipes.inputs.clear();
  OreDictionary.registerOre("dustCharcoal",new ItemStack(new Object()));
  PortedEngineeringRecipes.register(new ItemStack(material),base,new ItemStack(upgrade));
  check(IERecipes.outputs.size()==11 && IERecipes.inputs.get(10)[5].equals("dustCharcoal"));
 }
}
