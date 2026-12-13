import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.BottlingMachineRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerPotionRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidRegistry;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;

public class MixerPotionLegacyMetadataTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static MixerRecipe transition(int in,int out,ItemStack item){
  for(MixerRecipe r:MixerRecipe.getRecipes()){
   FluidStack f=r.getFluidInput();
   if(f.tag!=null && f.tag.getInteger("IEPotionMeta")==in && r.getFluidOutput().tag.getInteger("IEPotionMeta")==out && r.plan(f,new ItemStack[]{item})!=null) return r;
  }
  return null;
 }
 static int transitionCount(int in,int out,ItemStack item){
  int n=0;for(MixerRecipe r:MixerRecipe.getRecipes()) {
   FluidStack f=r.getFluidInput();
   if(f.tag!=null && f.tag.getInteger("IEPotionMeta")==in && r.getFluidOutput().tag.getInteger("IEPotionMeta")==out && r.plan(f,new ItemStack[]{item})!=null)n++;
  }
  return n;
 }
 static MixerRecipe water(int out,ItemStack item){
  FluidStack input=new FluidStack(FluidRegistry.WATER,1000);
  for(MixerRecipe r:MixerRecipe.getRecipes()) if(r.getFluidOutput().tag.getInteger("IEPotionMeta")==out && r.plan(input,new ItemStack[]{item})!=null) return r;
  return null;
 }
 static class Energy implements IEnergyStorage {
  int value=6400;
  public int getEnergyStored(){return value;} public int getMaxEnergyStored(){return 6400;}
  public int receiveEnergy(int n,boolean s){return 0;}
  public int extractEnergy(int n,boolean s){int got=Math.min(n,value);if(!s)value-=got;return got;}
 }
 static int bottles(int meta){int n=0;for(BottlingMachineRecipe b:BottlingMachineRecipe.recipes)if(b.output.getItemDamage()==meta)n++;return n;}
 public static void main(String[] args){
  // These numeric checks distinguish actual 1.7.10 flags from the simplified 100/200 test fixtures.
  check(PotionHelper.applyIngredient(0,"wart")==16);
  check(PotionHelper.applyIngredient(16,"gunpowder")==0);
  check(PotionHelper.applyIngredient(16,"sugar")==8194);
  check(PotionHelper.applyIngredient(16,"fermented")==8200);
  check(PotionHelper.applyIngredient(8194,"gunpowder")==16386);
  check(PotionHelper.applyIngredient(16386,"redstone")==16450);
  check(PotionHelper.applyIngredient(16386,"fermented")==24586);
  check(MixerPotionRecipe.register(new Fluid("legacy")));
  check(transition(16,8194,new ItemStack(Items.sugar))!=null);
  check(transition(16,8200,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(16,8200,new ItemStack(Items.sugar))==null && bottles(8200)==1);
  // Weakness can be obtained from water, awkward potion, regeneration or strength,
  // but those distinct sources must not duplicate weakness -> extended weakness.
  check(transitionCount(8200,8264,new ItemStack(Items.redstone))==1);
  check(transitionCount(8193,8200,new ItemStack(Items.fermented_spider_eye))==1);
  check(transitionCount(8201,8200,new ItemStack(Items.fermented_spider_eye))==1);
  check(transitionCount(16,8200,new ItemStack(Items.fermented_spider_eye))==1);
  check(transition(8194,16386,new ItemStack(Items.gunpowder))!=null);
  check(transition(16386,16450,new ItemStack(Items.redstone))!=null);
  check(transition(16386,24586,new ItemStack(Items.fermented_spider_eye))!=null);
  check(PotionHelper.applyIngredient(8226,"redstone")==8258);
  check(PotionHelper.applyIngredient(8258,"glowstone")==8226);
  check(transition(8258,8226,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(16450,16418,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(8258,8226,new ItemStack(Items.redstone))==null);
  MixerRecipe reverse=transition(8258,8226,new ItemStack(Items.glowstone_dust));
  MultiFluidTank reverseTank=new MultiFluidTank(2000);reverseTank.fill(reverse.getFluidInput(),true);
  ItemStack[] reverseItems={new ItemStack(Items.glowstone_dust)};Energy reverseEnergy=new Energy();MixerProcess reverseProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(reverseProcess.tick(reverseTank,reverseEnergy,reverseItems,true)==MixerProcess.Result.PROGRESSED);
  check(reverseProcess.tick(reverseTank,reverseEnergy,reverseItems,true)==MixerProcess.Result.COMPLETED);
  check(reverseEnergy.value==0 && reverseItems[0]==null && reverseTank.getFluid().isFluidEqual(reverse.getFluidOutput()));
  check(transition(8226,8258,new ItemStack(Items.redstone))!=null);
  check(transition(16418,16450,new ItemStack(Items.redstone))!=null);
  check(transition(8226,8258,new ItemStack(Items.glowstone_dust))==null);
  // Instant healing has no longer duration, so the trade-off must not be registered.
  check(transition(8229,8261,new ItemStack(Items.redstone))==null);
  check(transition(8261,8229,new ItemStack(Items.glowstone_dust))==null);
  int glowCount=0;
  for(MixerRecipe r:MixerRecipe.getRecipes()) {
   FluidStack in=r.getFluidInput();
   if(in.tag!=null && in.tag.getInteger("IEPotionMeta")==16450 && r.getFluidOutput().tag.getInteger("IEPotionMeta")==16418
     && r.plan(in,new ItemStack[]{new ItemStack(Items.glowstone_dust)})!=null) glowCount++;
  }
  check(glowCount==1);
  MixerRecipe trade=transition(8226,8258,new ItemStack(Items.redstone));
  MultiFluidTank tradeTank=new MultiFluidTank(2000);tradeTank.fill(trade.getFluidInput(),true);
  ItemStack[] tradeItems={new ItemStack(Items.redstone)};Energy tradeEnergy=new Energy();MixerProcess tradeProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(tradeProcess.tick(tradeTank,tradeEnergy,tradeItems,true)==MixerProcess.Result.PROGRESSED);
  check(tradeProcess.tick(tradeTank,tradeEnergy,tradeItems,true)==MixerProcess.Result.COMPLETED);
  check(tradeEnergy.value==0 && tradeItems[0]==null && tradeTank.getFluid().isFluidEqual(trade.getFluidOutput()));

  check(bottles(16386)==1 && bottles(16450)==1 && bottles(24586)==1);
  check(bottles(16400)==1); // splash mundane can be combined with nether wart
  // 1.7.10 mundane (8192), extended mundane (64), thick (32).
  check(PotionHelper.applyIngredient(0,"sugar")==8192);
  check(PotionHelper.applyIngredient(0,"redstone")==64);
  check(PotionHelper.applyIngredient(0,"glowstone")==32);
  check(water(8192,new ItemStack(Items.sugar))!=null && water(8192,new ItemStack(Items.blaze_powder))!=null);
  check(water(64,new ItemStack(Items.redstone))!=null && water(32,new ItemStack(Items.glowstone_dust))!=null);
  check(water(16384,new ItemStack(Items.gunpowder))==null); // Not a 1.9 splash water bottle.
  check(water(8192,new ItemStack(Items.fish,1,3))==null);
  check(transition(8192,16384,new ItemStack(Items.gunpowder))!=null);
  // Effectless intermediate metadata transitions follow the 1.7.10 brewing bits.
  check(transition(16,80,new ItemStack(Items.redstone))!=null);
  check(transition(16,48,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(8192,8256,new ItemStack(Items.redstone))!=null);
  check(transition(8192,8224,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(8192,8208,new ItemStack(Items.nether_wart))!=null);
  check(transition(64,32,new ItemStack(Items.glowstone_dust))!=null);
  check(transition(32,64,new ItemStack(Items.redstone))!=null);
  check(transition(64,80,new ItemStack(Items.nether_wart))!=null);
  check(transition(32,48,new ItemStack(Items.nether_wart))!=null);
  check(transition(16384,16400,new ItemStack(Items.nether_wart))!=null);
  check(transitionCount(8192,16384,new ItemStack(Items.gunpowder))==1);
  check(transition(80,8258,new ItemStack(Items.sugar))!=null);
  check(transition(48,8226,new ItemStack(Items.sugar))!=null);
  MixerRecipe modifiedBase=transition(16,80,new ItemStack(Items.redstone));
  MultiFluidTank intermediateTank=new MultiFluidTank(2000);intermediateTank.fill(modifiedBase.getFluidInput(),true);
  ItemStack[] intermediateInputs={new ItemStack(Items.redstone)};Energy intermediateEnergy=new Energy();MixerProcess intermediateProcess=new MixerProcess();
  for(int i=0;i<999;i++)check(intermediateProcess.tick(intermediateTank,intermediateEnergy,intermediateInputs,true)==MixerProcess.Result.PROGRESSED);
  check(intermediateProcess.tick(intermediateTank,intermediateEnergy,intermediateInputs,true)==MixerProcess.Result.COMPLETED);
  check(intermediateEnergy.value==0 && intermediateInputs[0]==null && intermediateTank.getFluid().isFluidEqual(modifiedBase.getFluidOutput()));
  intermediateInputs[0]=new ItemStack(Items.sugar);intermediateEnergy.value=6400;
  for(int i=0;i<999;i++)check(intermediateProcess.tick(intermediateTank,intermediateEnergy,intermediateInputs,true)==MixerProcess.Result.PROGRESSED);
  check(intermediateProcess.tick(intermediateTank,intermediateEnergy,intermediateInputs,true)==MixerProcess.Result.COMPLETED);
  check(intermediateEnergy.value==0 && intermediateInputs[0]==null && intermediateTank.getFluid().tag.getInteger("IEPotionMeta")==8258);

  check(transition(8192,8200,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(64,8264,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(32,8232,new ItemStack(Items.fermented_spider_eye))!=null);
  check(transition(16384,24584,new ItemStack(Items.fermented_spider_eye))!=null);
  check(bottles(8192)==1 && bottles(64)==1 && bottles(32)==1 && bottles(16384)==1);
  MultiFluidTank tank=new MultiFluidTank(2000);tank.fill(new FluidStack(FluidRegistry.WATER,1000),true);
  ItemStack[] inventory={new ItemStack(Items.redstone)}; Energy energy=new Energy(); MixerProcess process=new MixerProcess();
  for(int i=0;i<999;i++)check(process.tick(tank,energy,inventory,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,energy,inventory,true)==MixerProcess.Result.COMPLETED && energy.value==0 && inventory[0]==null);
  check(tank.getFluid().tag.getInteger("IEPotionMeta")==64);
  inventory[0]=new ItemStack(Items.fermented_spider_eye);energy.value=6400;
  for(int i=0;i<999;i++)check(process.tick(tank,energy,inventory,true)==MixerProcess.Result.PROGRESSED);
  check(process.tick(tank,energy,inventory,true)==MixerProcess.Result.COMPLETED && energy.value==0 && inventory[0]==null);
  check(tank.getFluid().tag.getInteger("IEPotionMeta")==8264);
  // Corrupting water breathing yields Harming in pre-1.9 metadata.
  check(transition(8205,8204,new ItemStack(Items.fermented_spider_eye))!=null);
 }
}
