import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityAutoWorkbench;
import cofh.api.energy.IEnergyContainerItem;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class AutoWorkbenchTileTest {
    static class Battery extends Item implements IEnergyContainerItem {
        public int receiveEnergy(ItemStack s,int amount,boolean simulate) { int n=Math.min(amount,1000-s.energy); if(!simulate)s.energy+=n; return n; }
        public int extractEnergy(ItemStack s,int n,boolean sim) { return 0; }
        public int getEnergyStored(ItemStack s) { return s.energy; }
        public int getMaxEnergyStored(ItemStack s) { return 1000; }
    }
    static class Target extends net.minecraft.tileentity.TileEntity implements net.minecraft.inventory.ISidedInventory {
        ItemStack value; int insertedSide=-1; boolean fail,reenter,guarded; TileEntityAutoWorkbench machine;
        public int getSizeInventory(){return 1;} public ItemStack getStackInSlot(int i){return value;}
        public ItemStack decrStackSize(int i,int n){return null;} public ItemStack getStackInSlotOnClosing(int i){return null;}
        public void setInventorySlotContents(int i,ItemStack s){
            value=s; if(reenter) { guarded=!machine.isEmptyForDismantling(); machine.updateEntity(); }
            if(fail) throw new RuntimeException("after insert");
        }
        public String getInventoryName(){return "test";} public boolean hasCustomInventoryName(){return false;}
        public int getInventoryStackLimit(){return 64;} public boolean isUseableByPlayer(EntityPlayer p){return false;}
        public void openInventory(){} public void closeInventory(){} public boolean isItemValidForSlot(int i,ItemStack s){return true;}
        public int[] getAccessibleSlotsFromSide(int side){insertedSide=side;return new int[]{0};}
        public boolean canInsertItem(int i,ItemStack s,int side){return true;} public boolean canExtractItem(int i,ItemStack s,int side){return false;}
    }
    static void check(boolean b) { if(!b)throw new AssertionError(); }
    static TileEntityAutoWorkbench[] create(World world,int facing,boolean mirror) {
        TileEntityAutoWorkbench[] parts=new TileEntityAutoWorkbench[18];
        for(int i=0;i<18;i++) {
            TileEntityAutoWorkbench t=new TileEntityAutoWorkbench(); t.formed=true;t.pos=i;t.facing=facing;t.mirrored=mirror;
            t.offset=TileEntityAutoWorkbench.partOffset(i,facing,mirror); world.put(10+t.offset[0],50+t.offset[1],10+t.offset[2],t);parts[i]=t;
        }
        return parts;
    }
    public static void main(String[] args) {
        IEContent.itemBlueprint=new ItemEngineersBlueprint(); Item ingredient=new Item(), product=new Item();
        BlueprintCraftingRecipe recipe=new BlueprintCraftingRecipe(); recipe.inputs=new Object[]{new ItemStack(ingredient,2)};recipe.output=new ItemStack(product,3);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        // Item callbacks must not re-enter the tick, inventory API, recipe selection or RF port.
        World guardedWorld=new World(); final TileEntityAutoWorkbench[] guardedParts=create(guardedWorld,2,false);
        final TileEntityAutoWorkbench guardedMaster=guardedParts[13];final EntityPlayer guardedPlayer=new EntityPlayer();guardedPlayer.worldObj=guardedWorld;
        final int[] callbackCalls={0};
        final Item callbackItem=new Item(){public boolean hasContainerItem(ItemStack stack){
            callbackCalls[0]++;guardedMaster.updateEntity();
            check(!guardedMaster.selectRecipe(guardedPlayer,-1));
            check(!guardedParts[9].canInsertItem(1,stack,0) && !guardedParts[9].canExtractItem(1,stack,0) && !guardedParts[14].canExtractItem(17,null,0));
            check(guardedParts[9].receiveEnergy(ForgeDirection.NORTH,1,false)==0);
            check(guardedMaster.decrStackSize(1,1)==null && guardedMaster.getStackInSlotOnClosing(1)==null);
            guardedMaster.setInventorySlotContents(1,null);
            return false;
        }};
        BlueprintCraftingRecipe guardedRecipe=new BlueprintCraftingRecipe();guardedRecipe.inputs=new Object[]{new ItemStack(callbackItem)};guardedRecipe.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{guardedRecipe};
        guardedMaster.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));guardedMaster.setInventorySlotContents(1,new ItemStack(callbackItem));
        check(guardedMaster.selectRecipe(guardedPlayer,0) && guardedParts[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        guardedMaster.updateEntity();
        check(callbackCalls[0]==1 && guardedMaster.getProgress()==1 && guardedMaster.getStoredEnergy()==128 && guardedMaster.getStackInSlot(1)!=null);
        // Direct mutation through a live stack and recipe registry replacement bypass
        // inventory setters; the snapshot and selection check must detect both.
        for (int attack=0;attack<2;attack++) {
            final int mode=attack; World badWorld=new World();final TileEntityAutoWorkbench[] badParts=create(badWorld,2,false);
            final TileEntityAutoWorkbench machine=badParts[13];EntityPlayer user=new EntityPlayer();user.worldObj=badWorld;
            Item badItem=new Item(){public boolean hasContainerItem(ItemStack stack){
                if(mode==0) machine.getStackInSlot(1).stackSize=0;
                else BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[0];
                return false;
            }};
            BlueprintCraftingRecipe badRecipe=new BlueprintCraftingRecipe();badRecipe.inputs=new Object[]{new ItemStack(badItem)};badRecipe.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{badRecipe};
            machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));machine.setInventorySlotContents(1,new ItemStack(badItem));
            check(machine.selectRecipe(user,0) && badParts[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            machine.updateEntity();
            check(machine.getProgress()==0 && machine.getStoredEnergy()==256 && machine.getStackInSlot(17)==null);
        }
        // Full operation including Forge callbacks and the real controller commit.
        for(int scenario=0;scenario<4;scenario++) {
            final int mode=scenario; World rw=new World();final TileEntityAutoWorkbench[] rp=create(rw,2,false);
            final TileEntityAutoWorkbench rm=rp[13];EntityPlayer player=new EntityPlayer();player.worldObj=rw;
            final Item empty=new Item();final int[] callbacks={0};
            Item filled=new Item(){
                public boolean hasContainerItem(ItemStack s){return true;}
                public ItemStack getContainerItem(ItemStack s){
                    callbacks[0]++;check(s.stackSize==1);rm.updateEntity();
                    if(mode==2)return null;
                    if(mode==3)rm.getStackInSlot(1).stackSize=3;
                    return new ItemStack(empty);
                }
            };
            BlueprintCraftingRecipe rr=new BlueprintCraftingRecipe();rr.inputs=new Object[]{new ItemStack(filled)};rr.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{rr};
            rm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));rm.setInventorySlotContents(1,new ItemStack(filled,2));
            if(mode==1)for(int i=2;i<=16;i++)rm.setInventorySlotContents(i,new ItemStack(new Item()));
            check(rm.selectRecipe(player,0));for(int i=0;i<90;i++)check(rp[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            for(int i=0;i<179;i++)rm.updateEntity();
            check(rm.getProgress()==179 && rm.getStoredEnergy()==128 && callbacks[0]==0);
            rm.updateEntity(); check(callbacks[0]==1 && rm.getStoredEnergy()==(mode==0?0:128));
            if(mode==0)check(rm.getProgress()==0 && rm.getStackInSlot(1).stackSize==1 && rm.getStackInSlot(2).getItem()==empty && rm.getStackInSlot(17).getItem()==product);
            if(mode==1) {
                check(rm.getProgress()==179 && rm.getStackInSlot(1).stackSize==2 && rm.getStackInSlot(17)==null);
                check(rp[9].canExtractItem(2,rp[9].getStackInSlot(2),0));
                check(rp[9].decrStackSize(2,1)!=null);
                rm.updateEntity();
                check(rm.getProgress()==0 && rm.getStoredEnergy()==0 && callbacks[0]==2 && rm.getStackInSlot(2).getItem()==empty && rm.getStackInSlot(17).getItem()==product);
            }
            if(mode==2)check(rm.getProgress()==0 && rm.getStackInSlot(1).stackSize==2 && rm.getStackInSlot(17)==null);
            if(mode==3)check(rm.getProgress()==0 && rm.getStackInSlot(1).stackSize==3 && rm.getStackInSlot(17)==null);
        }
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true}) {
            World w=new World(); TileEntityAutoWorkbench[] parts=create(w,facing,mirror); TileEntityAutoWorkbench m=parts[13];
            EntityPlayer player=new EntityPlayer(); player.worldObj=w;
            check(m.hasIntactStructure() && parts[9].master()==m && m.master()==null && m.canAccessContainer(player));
            check(m.isEmptyForDismantling() && !m.hasOwner());
            m.setOwner(player); check(m.hasOwner() && parts[9].hasOwner());
            Protection.deny=true; check(!m.canAccessContainer(player)); Protection.deny=false;
            player.edit=false; check(!m.canAccessContainer(player)); player.edit=true;
            m.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint)); m.setInventorySlotContents(1,new ItemStack(ingredient,2));
            check(!m.isEmptyForDismantling());
            check(!m.selectRecipe(player,1) && m.selectRecipe(player,0));
            check(parts[9].canInsertItem(1,new ItemStack(ingredient),0) && !parts[9].canInsertItem(0,new ItemStack(ingredient),0));
            for(int side=0;side<6;side++) {
                int[] slots=parts[9].getAccessibleSlotsFromSide(side); check(slots.length==16 && slots[0]==1 && slots[15]==16);
                check(parts[9].canExtractItem(1,m.getStackInSlot(1),side) && parts[9].canExtractItem(16,null,side));
                check(!parts[9].canExtractItem(0,null,side) && !parts[9].canExtractItem(17,null,side));
                check(parts[14].canExtractItem(17,null,side) && !parts[14].canExtractItem(1,null,side));
                check(!parts[0].canExtractItem(1,null,side));
            }
            int[] missingPort=TileEntityAutoWorkbench.partOffset(0,facing,mirror);
            w.unloaded.add(World.key(10+missingPort[0],50+missingPort[1],10+missingPort[2]));
            check(!parts[9].canExtractItem(1,m.getStackInSlot(1),0) && !parts[14].canExtractItem(17,null,0));
            w.unloaded.clear();
            check(parts[9].receiveEnergy(ForgeDirection.NORTH,1000,true)==256 && m.getStoredEnergy()==0);
            for(int i=0;i<90;i++) check(parts[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            w.powered=true; m.updateEntity(); check(m.getProgress()==0 && m.getStoredEnergy()==23040);
            w.powered=false; for(int i=0;i<10;i++) m.updateEntity(); check(m.getProgress()==10 && m.getStoredEnergy()==21760);
            NBTTagCompound source=new NBTTagCompound(); source.setInteger("beltFacing",5); m.setOriginalTileData(source);
            source.setInteger("beltFacing",3); check(m.getOriginalTileData().getInteger("beltFacing")==5);
            NBTTagCompound saved=new NBTTagCompound(); m.writeCustomNBT(saved,false);
            World reload=new World(); TileEntityAutoWorkbench[] newParts=create(reload,facing,mirror); TileEntityAutoWorkbench restored=newParts[13]; restored.readCustomNBT(saved,false);
            check(restored.hasIntactStructure() && restored.getProgress()==10 && restored.hasOwner());
            NBTTagCompound copy=restored.getOriginalTileData(); copy.setInteger("beltFacing",2);
            check(restored.getOriginalTileData().getInteger("beltFacing")==5);
            int[] missing=TileEntityAutoWorkbench.partOffset(0,facing,mirror); reload.unloaded.add(World.key(10+missing[0],50+missing[1],10+missing[2]));
            restored.updateEntity(); check(restored.getProgress()==10 && restored.getStoredEnergy()==21760);
            reload.unloaded.clear(); for(int i=10;i<180;i++) restored.updateEntity();
            check(restored.getStackInSlot(1)==null && restored.getStackInSlot(17).stackSize==3 && restored.getStoredEnergy()==0);
            player.worldObj=reload; player.inventory.items[0]=new ItemStack(new Battery());
            check(newParts[9].receiveEnergy(ForgeDirection.NORTH,200,false)==200);
            Protection.deny=true; check(!restored.chargeHeldItem(player) && restored.getStoredEnergy()==200);
            Protection.deny=false;
            int[] port=TileEntityAutoWorkbench.partOffset(9,facing,mirror);
            Protection.deniedPosition=World.key(10+port[0],50+port[1],10+port[2]);
            check(!restored.chargeHeldItem(player) && restored.getStoredEnergy()==200); Protection.deniedPosition=null;
            player.distance=100; check(!restored.chargeHeldItem(player));
            player.distance=0; check(restored.chargeHeldItem(player) && restored.getStoredEnergy()==0 && player.getHeldItem().energy==200);
            check(player.inventory.dirty>0 && !restored.chargeHeldItem(player));
            check(newParts[9].receiveEnergy(ForgeDirection.NORTH,200,false)==200);
            player.inventory.items[0]=new ItemStack(new Battery() {
                public int receiveEnergy(ItemStack stack,int amount,boolean simulate) {
                    if (!simulate) {
                        check(!restored.chargeHeldItem(player));
                        check(newParts[9].receiveEnergy(ForgeDirection.NORTH,1,false)==0);
                        player.inventory.currentItem=1;
                    }
                    return super.receiveEnergy(stack,amount,simulate);
                }
            });
            check(!restored.chargeHeldItem(player) && restored.getStoredEnergy()==0 && player.inventory.items[0].energy==0);
            player.inventory.currentItem=0;
            NBTTagCompound invalid=new NBTTagCompound(); restored.writeCustomNBT(invalid,false); invalid.setInteger("Energy",-400);
            restored.readCustomNBT(invalid,false); check(restored.getStoredEnergy()==0);

            World outputWorld=new World(); TileEntityAutoWorkbench[] outputParts=create(outputWorld,facing,mirror); TileEntityAutoWorkbench outputMaster=outputParts[13];
            int[] out=TileEntityAutoWorkbench.partOffset(14,facing,mirror);
            int px=10+out[0], py=50+out[1], pz=10+out[2]; int tx=px+out[0], ty=py, tz=pz+out[2];
            Target target=new Target(); target.machine=outputMaster; outputWorld.put(tx,ty,tz,target);
            outputMaster.setInventorySlotContents(17,new ItemStack(product,20)); outputMaster.updateEntity();
            check(target.value==null && outputMaster.getStackInSlot(17).stackSize==20);
            player.worldObj=outputWorld; outputMaster.setOwner(player);
            Protection.deniedPosition=World.key(tx,ty,tz); outputMaster.updateEntity(); check(target.value==null);
            Protection.deniedPosition=World.key(px,py,pz); outputMaster.updateEntity(); check(target.value==null);
            Protection.deniedPosition=null; outputWorld.unloaded.add(World.key(tx,ty,tz)); outputMaster.updateEntity(); check(target.value==null);
            outputWorld.unloaded.clear();
            final int[] calls={0}; final ItemStack live=outputMaster.getStackInSlot(17);
            Protection.hook=new Runnable(){public void run(){if(++calls[0]==5)live.stackSize--;}};
            outputMaster.updateEntity();Protection.hook=null;
            check(calls[0]>=5 && target.value==null && outputMaster.getStackInSlot(17).stackSize==19);
            outputMaster.setInventorySlotContents(17,new ItemStack(product,20));
            target.reenter=true; outputMaster.updateEntity();
            int expectedSide=out[0]>0 ? 4 : out[0]<0 ? 5 : out[2]>0 ? 2 : 3;
            check(target.value.stackSize==16 && outputMaster.getStackInSlot(17).stackSize==4 && target.insertedSide==expectedSide && target.guarded);
            outputMaster.updateEntity(); check(target.value.stackSize==20 && outputMaster.getStackInSlot(17)==null);
            target.value=null; target.guarded=false; outputMaster.setInventorySlotContents(17,new ItemStack(product,16));
            outputMaster.updateEntity(); check(target.guarded && outputMaster.isEmptyForDismantling() && target.value.stackSize==16);
            target.value=null; target.fail=true; target.reenter=false; outputMaster.setInventorySlotContents(17,new ItemStack(product,20));
            try { outputMaster.updateEntity(); throw new AssertionError(); } catch(RuntimeException expected) {}
            check(target.value.stackSize==16 && outputMaster.getStackInSlot(17).stackSize==4);
            target.fail=false; outputMaster.updateEntity(); check(target.value.stackSize==20 && outputMaster.getStackInSlot(17)==null);
        }
    }
}
