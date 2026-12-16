import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess;
import blusunrize.immersiveengineering.common.blocks.metal.MixerProcess.Result;
import blusunrize.immersiveengineering.common.util.inventory.MultiFluidTank;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
public class MixerContainerProcessTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static FluidStack fluid(String s,int n){return new FluidStack(s,n,"");}
 static class Energy implements IEnergyStorage {
  int value=10;
  public int getEnergyStored(){return value;} public int getMaxEnergyStored(){return 100;}
  public int extractEnergy(int n,boolean sim){int take=Math.min(n,value);if(!sim)value-=take;return take;}
  public int receiveEnergy(int n,boolean sim){if(!sim)value+=n;return n;}
 }
 static MultiFluidTank tank(){MultiFluidTank t=new MultiFluidTank(10);t.fill(fluid("in",1),true);return t;}
 public static void main(String[] args){
  final Item empty=new Item();
  Item filled=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
  MixerRecipe recipe=MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{new ItemStack(filled,2)},2);
  MultiFluidTank t=tank(); Energy e=new Energy();ItemStack[] inv={new ItemStack(filled,2),null};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED);
  check(inv[0].getItem()==empty && inv[0].stackSize==2 && inv[1]==null && e.value==8 && t.getFluid().isFluidEqual(fluid("out",1)));
  // Partly consumed input occupies its slot; no room for its containers.
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(filled,3)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.PAUSED);
  check(inv[0].stackSize==3 && e.value==10 && t.getFluid().isFluidEqual(fluid("in",1)));
  // Smaller stack frees a slot for remainders where the old first-slot plan would stall.
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(filled,3),new ItemStack(filled,2)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED);
  check(inv[0].getItem()==filled && inv[0].stackSize==3 && inv[1].getItem()==empty && inv[1].stackSize==2);
  // Prefer an ore alternative without a container, even when the earlier slot has one.
  MixerRecipe.removeRecipe(recipe);
  final Item ordinary=new Item();
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(filled));
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(ordinary));
  MixerRecipe ore=MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{"alternative"},2);
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(filled,2),new ItemStack(ordinary)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED);
  check(inv[0].getItem()==filled && inv[0].stackSize==2 && inv[1]==null);
  // Compact choice cannot fit its remainder, while the original order can merge it.
  final Item reusableRemainder=new Item(),blockedRemainder=new Item();
  Item large=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(reusableRemainder);}};
  Item small=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(blockedRemainder);}};
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(large));
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(small));
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(large,3),new ItemStack(small,2),new ItemStack(reusableRemainder,63)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED);
  check(inv[0].stackSize==2 && inv[1].stackSize==2 && inv[2].stackSize==64 && e.value==8);
  // Compact and ordinary plans both choose the blocked first slot; a bounded exclusion finds the second.
  net.minecraftforge.oredict.OreDictionary.getOres("skipFallback").add(new ItemStack(small));
  net.minecraftforge.oredict.OreDictionary.getOres("skipFallback").add(new ItemStack(large));
  MixerRecipe skipRecipe=MixerRecipe.addRecipe(fluid("skipOut",4),fluid("skipIn",1),new Object[]{"skipFallback"},8);
  MultiFluidTank skipTank=new MultiFluidTank(10);skipTank.fill(fluid("skipIn",1),true);Energy skipEnergy=new Energy();
  ItemStack[] skipItems={new ItemStack(small,2),new ItemStack(large,2),new ItemStack(reusableRemainder,63)};
  MixerProcess skipProcess=new MixerProcess();check(skipProcess.tick(skipTank,skipEnergy,skipItems,true)==Result.PROGRESSED);
  int[] skipPlan=skipProcess.writeToNBT().getIntArray("plan");check(skipPlan[0]==0 && skipPlan[1]==1);
  MixerProcess skipReload=new MixerProcess();skipReload.readFromNBT(skipProcess.writeToNBT());
  check(skipReload.tick(skipTank,skipEnergy,skipItems,true)==Result.PROGRESSED);
  check(skipReload.tick(skipTank,skipEnergy,skipItems,true)==Result.PROGRESSED);
  check(skipReload.tick(skipTank,skipEnergy,skipItems,true)==Result.COMPLETED);
  check(skipItems[0].stackSize==2 && skipItems[1].stackSize==1 && skipItems[2].stackSize==64 && skipEnergy.value==2);
  MixerRecipe.removeRecipe(skipRecipe);
  // Two blocked container slots must both be excluded before a valid choice is found.
  net.minecraftforge.oredict.OreDictionary.getOres("pairFallback").add(new ItemStack(small));
  net.minecraftforge.oredict.OreDictionary.getOres("pairFallback").add(new ItemStack(large));
  MixerRecipe pairRecipe=MixerRecipe.addRecipe(fluid("pairOut",4),fluid("pairIn",1),new Object[]{"pairFallback"},8);
  MultiFluidTank pairTank=new MultiFluidTank(10);pairTank.fill(fluid("pairIn",1),true);Energy pairEnergy=new Energy();
  ItemStack[] pairItems={new ItemStack(small,2),new ItemStack(small,2),new ItemStack(large,2),new ItemStack(reusableRemainder,63)};
  MixerProcess pairProcess=new MixerProcess();check(pairProcess.tick(pairTank,pairEnergy,pairItems,true)==Result.PROGRESSED);
  int[] pairPlan=pairProcess.writeToNBT().getIntArray("plan");check(pairPlan[0]==0 && pairPlan[1]==0 && pairPlan[2]==1);
  MixerProcess pairReload=new MixerProcess();pairReload.readFromNBT(pairProcess.writeToNBT());
  check(pairReload.tick(pairTank,pairEnergy,pairItems,true)==Result.PROGRESSED);
  check(pairReload.tick(pairTank,pairEnergy,pairItems,true)==Result.PROGRESSED);
  check(pairReload.tick(pairTank,pairEnergy,pairItems,true)==Result.COMPLETED);
  check(pairItems[0].stackSize==2 && pairItems[1].stackSize==2 && pairItems[2].stackSize==1 && pairItems[3].stackSize==64 && pairEnergy.value==2);
  MixerRecipe.removeRecipe(pairRecipe);
  // Pair 5/6 is the twenty-seventh occupied pair; preserve it on reload.
  MixerRecipe laterPair=MixerRecipe.addRecipe(fluid("laterPairOut",4),fluid("laterPairIn",1),new Object[]{"pairFallback"},8);
  MultiFluidTank laterTank=new MultiFluidTank(10);laterTank.fill(fluid("laterPairIn",1),true);Energy laterEnergy=new Energy();
  Item filler=new Item();ItemStack[] laterItems={new ItemStack(reusableRemainder,63),new ItemStack(filler,64),new ItemStack(filler,64),new ItemStack(filler,64),new ItemStack(filler,64),new ItemStack(small,2),new ItemStack(small,2),new ItemStack(large,2)};
  MixerProcess laterProcess=new MixerProcess();check(laterProcess.tick(laterTank,laterEnergy,laterItems,true)==Result.PROGRESSED);
  int[] laterPlan=laterProcess.writeToNBT().getIntArray("plan");check(laterPlan[5]==0 && laterPlan[6]==0 && laterPlan[7]==1);
  MixerProcess laterReload=new MixerProcess();laterReload.readFromNBT(laterProcess.writeToNBT());
  check(laterReload.tick(laterTank,laterEnergy,laterItems,true)==Result.PROGRESSED);
  check(laterReload.tick(laterTank,laterEnergy,laterItems,true)==Result.PROGRESSED);
  check(laterReload.tick(laterTank,laterEnergy,laterItems,true)==Result.COMPLETED);
  check(laterItems[5].stackSize==2 && laterItems[6].stackSize==2 && laterItems[7].stackSize==1 && laterItems[0].stackSize==64 && laterEnergy.value==2);
  MixerRecipe.removeRecipe(laterPair);
  // A callback in the newly tried allocation must not bypass ore-dictionary revalidation.
  final java.util.ArrayList<ItemStack> volatileSkip=net.minecraftforge.oredict.OreDictionary.getOres("volatileSkip");
  Item hostileSkip=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){volatileSkip.clear();return new ItemStack(reusableRemainder);}};
  volatileSkip.add(new ItemStack(small));volatileSkip.add(new ItemStack(hostileSkip));
  MixerRecipe hostileSkipRecipe=MixerRecipe.addRecipe(fluid("skipHostileOut",4),fluid("skipHostileIn",1),new Object[]{"volatileSkip"},8);
  MultiFluidTank hostileSkipTank=new MultiFluidTank(10);hostileSkipTank.fill(fluid("skipHostileIn",1),true);Energy hostileSkipEnergy=new Energy();
  ItemStack[] hostileSkipItems={new ItemStack(small,2),new ItemStack(hostileSkip,2),new ItemStack(reusableRemainder,63)};
  check(new MixerProcess().tick(hostileSkipTank,hostileSkipEnergy,hostileSkipItems,true)==Result.RESET);
  check(hostileSkipEnergy.value==10 && hostileSkipItems[0].stackSize==2 && hostileSkipItems[1].stackSize==2);
  MixerRecipe.removeRecipe(hostileSkipRecipe);
  // A blocked multistep operation with one possible allocation must not spend RF.
  MixerRecipe blockedRecipe=MixerRecipe.addRecipe(fluid("blockedOut",4),fluid("blockedIn",1),new Object[]{new ItemStack(filled,1)},8);
  MultiFluidTank blockedTank=new MultiFluidTank(10);blockedTank.fill(fluid("blockedIn",1),true);Energy blockedEnergy=new Energy();
  ItemStack[] blockedItems={new ItemStack(filled,2)};MixerProcess blockedProcess=new MixerProcess();
  check(blockedProcess.tick(blockedTank,blockedEnergy,blockedItems,true)==Result.PAUSED && blockedEnergy.value==10 && blockedProcess.getProgress()==0);
  blockedItems[0].stackSize=1;check(blockedProcess.tick(blockedTank,blockedEnergy,blockedItems,true)==Result.PROGRESSED && blockedEnergy.value==8);
  MixerRecipe.removeRecipe(blockedRecipe);
  // Two different, equally blocked alternatives also pause before payment.
  Item rejectedA=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
  Item rejectedB=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
  net.minecraftforge.oredict.OreDictionary.getOres("blockedAlternatives").add(new ItemStack(rejectedA));
  net.minecraftforge.oredict.OreDictionary.getOres("blockedAlternatives").add(new ItemStack(rejectedB));
  MixerRecipe bothBlocked=MixerRecipe.addRecipe(fluid("blockedOut2",4),fluid("blockedIn2",1),new Object[]{"blockedAlternatives"},8);
  blockedTank=new MultiFluidTank(10);blockedTank.fill(fluid("blockedIn2",1),true);blockedEnergy=new Energy();
  blockedItems=new ItemStack[]{new ItemStack(rejectedA,3),new ItemStack(rejectedB,2)};blockedProcess=new MixerProcess();
  check(blockedProcess.tick(blockedTank,blockedEnergy,blockedItems,true)==Result.PAUSED && blockedEnergy.value==10 && blockedProcess.getProgress()==0);
  MixerRecipe.removeRecipe(bothBlocked);
  // Multi-tick fallback is reserved before payment and survives a reload.
  final boolean[] changed={false};
  Item longLarge=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(changed[0]?blockedRemainder:reusableRemainder);}};
  Item longSmall=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(changed[0]?reusableRemainder:blockedRemainder);}};
  net.minecraftforge.oredict.OreDictionary.getOres("longFallback").add(new ItemStack(longLarge));net.minecraftforge.oredict.OreDictionary.getOres("longFallback").add(new ItemStack(longSmall));
  MixerRecipe longRecipe=MixerRecipe.addRecipe(fluid("longOut",4),fluid("longIn",1),new Object[]{"longFallback"},8);
  MultiFluidTank longTank=new MultiFluidTank(10);longTank.fill(fluid("longIn",1),true);Energy longEnergy=new Energy();
  ItemStack[] longItems={new ItemStack(longLarge,3),new ItemStack(longSmall,2),new ItemStack(reusableRemainder,63)};
  MixerProcess longProcess=new MixerProcess();check(longProcess.tick(longTank,longEnergy,longItems,true)==Result.PROGRESSED && longEnergy.value==8);
  int[] reserved=longProcess.writeToNBT().getIntArray("plan");check(reserved[0]==1 && reserved[1]==0);
  MixerProcess reloaded=new MixerProcess();reloaded.readFromNBT(longProcess.writeToNBT());
  check(reloaded.tick(longTank,longEnergy,longItems,true)==Result.PROGRESSED && reloaded.getProgress()==2);
  check(reloaded.tick(longTank,longEnergy,longItems,true)==Result.PROGRESSED && reloaded.getProgress()==3);
  changed[0]=true;check(reloaded.tick(longTank,longEnergy,longItems,true)==Result.PAUSED);
  check(reloaded.getProgress()==3 && longEnergy.value==4 && longItems[0].stackSize==3 && longItems[1].stackSize==2 && longTank.getFluid().isFluidEqual(fluid("longIn",1)));
  changed[0]=false;check(reloaded.tick(longTank,longEnergy,longItems,true)==Result.COMPLETED);
  check(longItems[0].stackSize==2 && longItems[1].stackSize==2 && longItems[2].stackSize==64 && longEnergy.value==2);
  MixerRecipe.removeRecipe(longRecipe);
  // If the alternate remainder callback changes the live inventory, abort without payment.
  final ItemStack[] fallbackLive=new ItemStack[3];
  Item hostileFallback=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){fallbackLive[1].stackSize--;return new ItemStack(reusableRemainder);}};
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(hostileFallback));
  fallbackLive[0]=new ItemStack(hostileFallback,3);fallbackLive[1]=new ItemStack(small,2);fallbackLive[2]=new ItemStack(reusableRemainder,63);
  t=tank();e=new Energy();check(new MixerProcess().tick(t,e,fallbackLive,true)==Result.RESET);
  check(e.value==10 && t.getFluid().isFluidEqual(fluid("in",1)) && fallbackLive[0].stackSize==3 && fallbackLive[1].stackSize==1);
  // Container detection must query one consumed item, not the whole input stack.
  Item countSensitive=new Item(){public boolean hasContainerItem(ItemStack s){return s.stackSize==1;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(countSensitive));
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(countSensitive,2),new ItemStack(ordinary,2)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED);
  check(inv[0].getItem()==countSensitive && inv[0].stackSize==2 && inv[1].getItem()==ordinary && inv[1].stackSize==1);
  // The Forge probe receives a copy and cannot mutate the real input stack.
  Item mutating=new Item(){public boolean hasContainerItem(ItemStack s){s.stackSize=99;return false;}};
  net.minecraftforge.oredict.OreDictionary.getOres("alternative").add(new ItemStack(mutating));
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(mutating)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.COMPLETED && inv[0]==null);
  MixerRecipe.removeRecipe(ore);
  // A container callback can alter the ore dictionary without touching the input slots.
  final java.util.ArrayList<ItemStack> volatileOre=net.minecraftforge.oredict.OreDictionary.getOres("volatile");
  Item oreMutator=new Item(){public boolean hasContainerItem(ItemStack s){return true;}
   public ItemStack getContainerItem(ItemStack s){volatileOre.clear();return new ItemStack(empty);}};
  volatileOre.add(new ItemStack(oreMutator));
  MixerRecipe volatileRecipe=MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{"volatile"},2);
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(oreMutator)};
  check(new MixerProcess().tick(t,e,inv,true)==Result.RESET);
  check(inv[0].getItem()==oreMutator && e.value==10 && t.getFluid().isFluidEqual(fluid("in",1)));
  MixerRecipe.removeRecipe(volatileRecipe);
  final java.util.ArrayList<ItemStack> energyOre=net.minecraftforge.oredict.OreDictionary.getOres("energyMutable");
  final Item energyIngredient=new Item();energyOre.add(new ItemStack(energyIngredient));
  MixerRecipe energyRecipe=MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{"energyMutable"},2);
  Energy hostileEnergy=new Energy(){public int extractEnergy(int n,boolean sim){int taken=super.extractEnergy(n,sim);if(!sim)energyOre.clear();return taken;}};
  t=tank();inv=new ItemStack[]{new ItemStack(energyIngredient)};
  check(new MixerProcess().tick(t,hostileEnergy,inv,true)==Result.RESET);
  check(inv[0].getItem()==energyIngredient && hostileEnergy.value==8 && t.getFluid().isFluidEqual(fluid("in",1)));
  MixerRecipe.removeRecipe(energyRecipe);
  // Callback changes a different live input: no output and no RF taken.
  final ItemStack[] live=new ItemStack[2]; final MixerProcess p=new MixerProcess();
  final MultiFluidTank[] refTank={tank()}; final Energy[] refEnergy={new Energy()}; final Result[] nested={null};
  Item hostile=new Item(){public boolean hasContainerItem(ItemStack s){return true;}
   public ItemStack getContainerItem(ItemStack s){live[1].stackSize--;nested[0]=p.tick(refTank[0],refEnergy[0],live,true);return new ItemStack(empty);}};
  MixerRecipe.removeRecipe(recipe);
  MixerRecipe hostileRecipe=MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{new ItemStack(hostile)},2);
  live[0]=new ItemStack(hostile);live[1]=new ItemStack(new Item(),2);
  check(p.tick(refTank[0],refEnergy[0],live,true)==Result.RESET && nested[0]==Result.PAUSED);
  check(live[0].getItem()==hostile && live[1].stackSize==1 && refEnergy[0].value==10 && refTank[0].getFluid().isFluidEqual(fluid("in",1)));
  MixerRecipe.removeRecipe(hostileRecipe);
  MixerRecipe.addRecipe(fluid("out",1),fluid("in",1),new Object[]{new ItemStack(filled,2)},2);
  t=tank();e=new Energy();inv=new ItemStack[]{new ItemStack(filled,2)};
  check(new MixerProcess().tick(t,e,inv,true,new MixerProcess.Context(){int n;public boolean valid(ItemStack[] i){return ++n<3;}})==Result.RESET);
  check(inv[0].getItem()==filled && e.value==10 && t.getFluid().isFluidEqual(fluid("in",1)));
 }
}
