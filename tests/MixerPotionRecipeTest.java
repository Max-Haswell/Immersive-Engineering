import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerPotionRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerPotionFluid;
import net.minecraft.nbt.NBTTagCompound;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.*;
public class MixerPotionRecipeTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static MixerRecipe output(int meta){for(MixerRecipe r:MixerRecipe.getRecipes())if(r.getFluidOutput().tag.getInteger("IEPotionMeta")==meta)return r;return null;}
 static MixerRecipe transition(FluidStack input, int out, ItemStack item) {
  for(MixerRecipe r:MixerRecipe.getRecipes()) if(r.getFluidOutput().tag.getInteger("IEPotionMeta")==out && r.plan(input,new ItemStack[]{item})!=null) return r;
  return null;
 }
 static BottlingMachineRecipe bottle(int meta){for(BottlingMachineRecipe b:BottlingMachineRecipe.recipes)if(b.output.getItemDamage()==meta)return b;return null;}
 static class Energy implements IEnergyStorage {
  int value=6400;public int getEnergyStored(){return value;}public int getMaxEnergyStored(){return 6400;}
  public int extractEnergy(int n,boolean s){int v=Math.min(value,n);if(!s)value-=v;return v;}public int receiveEnergy(int n,boolean s){return 0;}
 }
 public static void main(String[] args){
  check(!MixerPotionRecipe.register(null));
  MixerPotionFluid potion=new MixerPotionFluid("ie_potion");check(MixerPotionRecipe.register(potion));
  NBTTagCompound tag=new NBTTagCompound();tag.setInteger("IEPotionMeta",101);
  FluidStack colorStack=new FluidStack(potion,250,tag);
  check(potion.getColor(colorStack)==0x010101 && potion.getLocalizedName(colorStack).endsWith("potion-101"));
  tag.setInteger("IEPotionMeta",104);FluidStack another=new FluidStack(potion,250,tag);
  check(potion.getColor(another)==0x040404 && potion.getLocalizedName(another).endsWith("potion-104"));
  check(potion.getColor(new FluidStack(potion,1))==0xffffff && potion.getLocalizedName(new FluidStack(potion,1)).equals("generic"));
  tag.setString("IEPotionMeta","101");check(potion.getLocalizedName(new FluidStack(potion,1,tag)).equals("generic"));
  tag.setInteger("IEPotionMeta",-1);check(potion.getColor(new FluidStack(potion,1,tag))==0xffffff);
  tag.setInteger("IEPotionMeta",16);check(potion.getColor(new FluidStack(potion,1,tag))==0xffffff);
  tag.setInteger("IEPotionMeta",101);check(potion.getLocalizedName(new FluidStack(new Fluid("other"),1,tag)).equals("generic"));
  net.minecraft.item.Item originalPotion=Items.potionitem;
  Items.potionitem=new net.minecraft.item.ItemPotion(){public java.util.List<?> getEffects(int meta){throw new IllegalArgumentException();}};
  check(potion.getColor(new FluidStack(potion,1,tag))==0xffffff);
  Items.potionitem=new net.minecraft.item.ItemPotion(){public java.util.List<?> getEffects(int meta){return java.util.Collections.nCopies(33,new net.minecraft.potion.PotionEffect(1,10,0));}};
  check(potion.getColor(new FluidStack(potion,1,tag))==0xffffff);
  Items.potionitem=new net.minecraft.item.ItemPotion(){public java.util.List<?> getEffects(int meta){return java.util.Collections.singletonList("invalid");}};
  check(potion.getColor(new FluidStack(potion,1,tag))==0xffffff);
  Items.potionitem=originalPotion;
  check(MixerRecipe.getRecipes().size()>69 && BottlingMachineRecipe.recipes.size()>70);
  for(int i=1;i<=8;i++) {
   MixerRecipe r=output(100+i); BottlingMachineRecipe b=bottle(100+i);
   check(r.getFluidInput().tag.getInteger("IEPotionMeta")==16 && r.getFluidOutput().tag.getInteger("IEPotionMeta")==100+i);
   check(r.getEnergy()==6400 && b.fluid.isFluidEqual(r.getFluidOutput()) && b.output.getItemDamage()==100+i);
  }
  MixerRecipe recipe=MixerRecipe.getRecipes().get(0);
  BottlingMachineRecipe bottle=BottlingMachineRecipe.recipes.get(0);
  check(recipe.getEnergy()==6400 && recipe.getFluidInput().amount==1000 && recipe.getFluidOutput().amount==1000);
  check(recipe.getFluidOutput().tag.getInteger("IEPotionMeta")==16);
  check(bottle.fluid.amount==250 && bottle.fluid.getFluid()==potion && bottle.fluid.tag.getInteger("IEPotionMeta")==16);
  check(bottle.output.getItem()==Items.potionitem && bottle.output.getItemDamage()==16 && bottle.input.getItem()==Items.glass_bottle);
  FluidStack changed=recipe.getFluidOutput();changed.tag.setInteger("IEPotionMeta",17);
  check(recipe.getFluidOutput().tag.getInteger("IEPotionMeta")==16 && !changed.isFluidEqual(bottle.fluid));
  MultiFluidTank tank=new MultiFluidTank(8000);tank.fill(new FluidStack(FluidRegistry.WATER,1000),true);
  ItemStack[] items={new ItemStack(Items.nether_wart)};Energy e=new Energy();MixerProcess process=new MixerProcess();
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED);
  check(items[0]==null && e.value==0 && tank.getFluid().containsFluid(bottle.fluid));
  items[0]=new ItemStack(Items.sugar);e.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED && e.value==0);
  BottlingMachineRecipe speed=bottle(101);
  check(speed.output.getItemDamage()==101 && tank.getFluid().containsFluid(speed.fluid));
  check(!tank.getFluid().isFluidEqual(bottle.fluid));
  MixerRecipe fish=output(108);
  check(fish.plan(recipe.getFluidOutput(),new ItemStack[]{new ItemStack(Items.fish,1,0)})==null);
  check(fish.plan(recipe.getFluidOutput(),new ItemStack[]{new ItemStack(Items.fish,1,3)})!=null);
  check(fish.plan(changed,new ItemStack[]{new ItemStack(Items.fish,1,3)})==null);
  for(int i=1;i<=8;i++) {
   MixerRecipe extended=output(200+i), strong=output(300+i);
   if(i==3){check(extended==null && strong==null);continue;}
   check(extended!=null && strong!=null && bottle(200+i)!=null && bottle(300+i)!=null);
   check(extended.getFluidInput().tag.getInteger("IEPotionMeta")==100+i && strong.getFluidInput().tag.getInteger("IEPotionMeta")==100+i);
   check(extended.plan(extended.getFluidInput(),new ItemStack[]{new ItemStack(Items.redstone)})!=null);
   check(strong.plan(strong.getFluidInput(),new ItemStack[]{new ItemStack(Items.glowstone_dust)})!=null);
  }
  check(transition(output(201).getFluidOutput(),301,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(output(201|0x4000).getFluidOutput(),301|0x4000,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(output(201).getFluidOutput(),301,new ItemStack(Items.redstone))==null);
  check(transition(output(301).getFluidOutput(),201,new ItemStack(Items.redstone))!=null);
  check(transition(output(301|0x4000).getFluidOutput(),201|0x4000,new ItemStack(Items.redstone))!=null);
  check(transition(output(301).getFluidOutput(),201,new ItemStack(Items.glowstone_dust))==null);
  items[0]=new ItemStack(Items.redstone);e.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED && tank.getFluid().containsFluid(bottle(201).fluid));
  check(!tank.getFluid().isFluidEqual(speed.fluid));
  MixerRecipe splash=output(101|0x4000);BottlingMachineRecipe splashBottle=bottle(101|0x4000);
  check(splash!=null && splashBottle!=null && splash.getFluidInput().isFluidEqual(speed.fluid));
  check(splash.getEnergy()==6400 && splashBottle.output.getItemDamage()==(101|0x4000));
  check(splash.plan(output(101).getFluidOutput(),new ItemStack[]{new ItemStack(Items.gunpowder)})!=null);
  FluidStack splashSpeed=output(101|0x4000).getFluidOutput();
  check(transition(splashSpeed,201|0x4000,new ItemStack(Items.redstone))!=null);
  MultiFluidTank splashTank=new MultiFluidTank(2000); splashTank.fill(splashSpeed,true);
  ItemStack[] splashItems={new ItemStack(Items.redstone)}; Energy splashEnergy=new Energy(); MixerProcess splashProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(splashProcess.tick(splashTank,splashEnergy,splashItems,true)==MixerProcess.Result.PROGRESSED);
  check(splashProcess.tick(splashTank,splashEnergy,splashItems,true)==MixerProcess.Result.COMPLETED);
  check(splashItems[0]==null && splashEnergy.value==0 && splashTank.getFluid().isFluidEqual(bottle(201|0x4000).fluid));
  check(transition(splashSpeed,301|0x4000,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(splashSpeed,501|0x4000,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(splashSpeed,201,new ItemStack(Items.redstone))==null);
  check(transition(output(103|0x4000).getFluidOutput(),203|0x4000,new ItemStack(Items.redstone))==null);
  // Splash awkward brewing was introduced after 1.7.10.
  check(output(16|0x4000)==null && bottle(16|0x4000)==null);
  MixerRecipe awkwardWeakness=transition(recipe.getFluidOutput(),500,new ItemStack(Items.fermented_spider_eye));
  check(awkwardWeakness!=null && awkwardWeakness.getEnergy()==6400 && bottle(500)!=null);
  check(transition(changed,500,new ItemStack(Items.fermented_spider_eye))==null);
  check(transition(recipe.getFluidOutput(),500,new ItemStack(Items.sugar))==null);
  MultiFluidTank weakTank=new MultiFluidTank(2000);weakTank.fill(recipe.getFluidOutput(),true);
  ItemStack[] weakItems={new ItemStack(Items.fermented_spider_eye)};Energy weakEnergy=new Energy();MixerProcess weakProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(weakProcess.tick(weakTank,weakEnergy,weakItems,true)==MixerProcess.Result.PROGRESSED);
  check(weakProcess.tick(weakTank,weakEnergy,weakItems,true)==MixerProcess.Result.COMPLETED);
  check(weakItems[0]==null && weakEnergy.value==0 && weakTank.getFluid().isFluidEqual(bottle(500).fluid));
  MixerRecipe weakness=output(500);
  check(weakness!=null && weakness.getFluidInput().isFluidEqual(new FluidStack(FluidRegistry.WATER,1000)));
  check(bottle(500)!=null && output(800)!=null && bottle(800)!=null);
  check(output(501)!=null && output(601)!=null && output(701)!=null);
  check(output(502)==null && output(503)!=null && output(504)!=null && output(507)!=null);
  for(int i:new int[]{5,6,8}) {
   for(int tier:new int[]{100,200,300}) {
    FluidStack in=output(tier+i).getFluidOutput(); int transformed=tier+i+400;
    check(transition(in,transformed,new ItemStack(Items.fermented_spider_eye))!=null);
    check(transition(output((tier+i)|0x4000).getFluidOutput(),transformed|0x4000,new ItemStack(Items.fermented_spider_eye))!=null);
    check(bottle(transformed)!=null && bottle(transformed|0x4000)!=null);
   }
  }
  FluidStack waterBreathing=output(108).getFluidOutput();
  MultiFluidTank corruptionTank=new MultiFluidTank(2000);corruptionTank.fill(waterBreathing,true);
  ItemStack[] corruptionItems={new ItemStack(Items.fermented_spider_eye)}; Energy corruptionEnergy=new Energy(); MixerProcess corruptionProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(corruptionProcess.tick(corruptionTank,corruptionEnergy,corruptionItems,true)==MixerProcess.Result.PROGRESSED);
  check(corruptionProcess.tick(corruptionTank,corruptionEnergy,corruptionItems,true)==MixerProcess.Result.COMPLETED);
  check(corruptionItems[0]==null && corruptionEnergy.value==0 && corruptionTank.getFluid().isFluidEqual(bottle(508).fluid));
  check(output(501).plan(speed.fluid,new ItemStack[]{new ItemStack(Items.fermented_spider_eye)})==null); // only 250 mB
  check(output(501).plan(output(101).getFluidOutput(),new ItemStack[]{new ItemStack(Items.fermented_spider_eye)})!=null);
  items[0]=new ItemStack(Items.fermented_spider_eye);e.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED && tank.getFluid().containsFluid(bottle(601).fluid));
  items[0]=new ItemStack(Items.gunpowder);e.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,e,items,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,e,items,true)==MixerProcess.Result.COMPLETED && tank.getFluid().containsFluid(bottle(601|0x4000).fluid));

 }
}
