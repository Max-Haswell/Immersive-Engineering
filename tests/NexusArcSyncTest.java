import blusunrize.immersiveengineering.common.util.compat.haswellnexus.*;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import net.minecraft.item.*;
public class NexusArcSyncTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static class Custom extends ArcFurnaceRecipe {Custom(ItemStack o){super(o,"oreCopper",null,300,10);}}
 public static void main(String[] args){
  Item oldOre=new Item(),oldIngot=new Item(),cu=new Item(),pb=new Item(),n=new Item(),slag=new Item(),add=new Item();
  NexusStackMapping m=new NexusStackMapping(oldOre,oldIngot,cu,pb,n);
  ArcFurnaceRecipe copper=new ArcFurnaceRecipe(new ItemStack(oldIngot,2,0),"oreCopper",new ItemStack(slag,1,0),200,512,new ItemStack(add,1,0));copper.specialRecipeType="Ores";
  ArcFurnaceRecipe lead=new ArcFurnaceRecipe(new ItemStack(oldIngot,1,2),"dustLead",null,100,512);
  ArcFurnaceRecipe custom=new Custom(new ItemStack(oldIngot,1,0));
  ArcFurnaceRecipe tagged=new ArcFurnaceRecipe(new ItemStack(oldIngot,1,2),"dustLead",null,2,3);tagged.output.tagged=true;
  ArcFurnaceRecipe unchanged=new ArcFurnaceRecipe(new ItemStack(oldIngot,1,1),"dustAluminum",null,100,512);
  ArcFurnaceRecipe direct=new ArcFurnaceRecipe(new ItemStack(slag,1,0),new ItemStack(oldIngot,1,0),null,90,256,new ItemStack(oldIngot,1,2));
  ArcFurnaceRecipe multiple=new ArcFurnaceRecipe(new ItemStack(slag,1,0),new ItemStack(oldIngot,2,0),null,80,128);
  ArcFurnaceRecipe.recipeList.add(direct);ArcFurnaceRecipe.recipeList.add(multiple);
  ArcFurnaceRecipe.recipeList.add(copper);ArcFurnaceRecipe.recipeList.add(lead);ArcFurnaceRecipe.recipeList.add(custom);ArcFurnaceRecipe.recipeList.add(tagged);ArcFurnaceRecipe.recipeList.add(unchanged);
  check(NexusArcSync.synchronize(null)==0 && ArcFurnaceRecipe.recipeList.get(2)==copper);
  check(NexusArcSync.synchronize(m)==4);ArcFurnaceRecipe c=ArcFurnaceRecipe.recipeList.get(2),l=ArcFurnaceRecipe.recipeList.get(3);
  ArcFurnaceRecipe d=ArcFurnaceRecipe.recipeList.get(0);check(d.input instanceof java.util.ArrayList && d.additives[0] instanceof java.util.ArrayList && ((ItemStack)((java.util.ArrayList<?>)d.input).get(1)).item==n && ArcFurnaceRecipe.recipeList.get(1).input instanceof java.util.ArrayList && ArcFurnaceRecipe.recipeList.get(1).getInputSize()==2);
  check(c!=copper && c.output.item==n && c.output.meta==0 && c.output.stackSize==2 && c.slag==copper.slag && c.time==200 && c.energyPerTick==512 && c.specialRecipeType.equals("Ores") && c.oreInputString.equals("oreCopper") && c.additives[0]==copper.additives[0]);
  check(l.output.item==n && l.output.meta==2 && l.output.stackSize==1 && l.time==100);
  check(ArcFurnaceRecipe.recipeList.get(4)==custom && ArcFurnaceRecipe.recipeList.get(5)==tagged && ArcFurnaceRecipe.recipeList.get(6)==unchanged);
  check(NexusArcSync.synchronize(m)==0);
  java.util.ArrayList<ItemStack> local=new java.util.ArrayList<ItemStack>();local.add(new ItemStack(oldIngot,1,2));
  ArcFurnaceRecipe localRecipe=new ArcFurnaceRecipe(new ItemStack(slag,1,0),local,null,70,111,local);ArcFurnaceRecipe.recipeList.add(localRecipe);
  check(NexusArcSync.synchronize(m)==1);
  ArcFurnaceRecipe updated=ArcFurnaceRecipe.recipeList.get(7);
  check(updated.input!=local && ((java.util.ArrayList<?>)updated.input).size()==2 && ((ItemStack)((java.util.ArrayList<?>)updated.additives[0]).get(1)).item==n && updated.time==70 && updated.energyPerTick==111);
  check(local.size()==1 && NexusArcSync.synchronize(m)==0);
 }
}
