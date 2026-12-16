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
        ItemStack value; int insertedSide=-1; boolean fail,reenter,guarded,nbtGuarded; TileEntityAutoWorkbench machine, part; EntityPlayer player;
        public int getSizeInventory(){return 1;} public ItemStack getStackInSlot(int i){return value;}
        public ItemStack decrStackSize(int i,int n){return null;} public ItemStack getStackInSlotOnClosing(int i){return null;}
        public void setInventorySlotContents(int i,ItemStack s){
            value=s; if(reenter) {
                guarded=!machine.isEmptyForDismantling() && !machine.canModifyInventory(); machine.updateEntity();
                check(machine.decrStackSize(17,1)==null);machine.setInventorySlotContents(17,null);
                check(!machine.selectRecipe(player,-1) && !machine.cycleRecipe(player,1) && !machine.chargeHeldItem(player));
                check(part.receiveEnergy(ForgeDirection.NORTH,1,false)==0);
                boolean a=false,b=false;try { machine.readCustomNBT(new NBTTagCompound(),false); } catch(IllegalStateException expected) { a=true; }
                try { part.readCustomNBT(new NBTTagCompound(),true); } catch(IllegalStateException expected) { b=true; }
                nbtGuarded=a && b;
            }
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
        World edgeWorld=new World();TileEntityAutoWorkbench edge=new TileEntityAutoWorkbench();edge.formed=true;edge.pos=13;edge.facing=2;edge.offset=new int[]{0,0,0};edgeWorld.put(Integer.MAX_VALUE,50,10,edge);check(!edge.hasIntactStructure());

        // Formation assigns ownership before the structure is marked formed.
        TileEntityAutoWorkbench unformed=new TileEntityAutoWorkbench();int before=Protection.ownerAssignments;
        unformed.setOwner(new EntityPlayer());check(Protection.ownerAssignments==before+1);
        unformed.setOwner(new EntityPlayer());check(Protection.ownerAssignments==before+1);
        // An edge structure must not reach an inventory at the wrapped world coordinate.
        World boundary=new World();TileEntityAutoWorkbench[] edgeParts=new TileEntityAutoWorkbench[18];
        int[] edgePort=TileEntityAutoWorkbench.partOffset(TileEntityAutoWorkbench.OUTPUT_PORT,2,false);
        int cx=edgePort[0]>0?Integer.MAX_VALUE-1:edgePort[0]<0?Integer.MIN_VALUE+1:10;
        int cz=edgePort[2]>0?Integer.MAX_VALUE-1:edgePort[2]<0?Integer.MIN_VALUE+1:10;
        for(int i=0;i<18;i++){TileEntityAutoWorkbench t=new TileEntityAutoWorkbench();t.formed=true;t.pos=i;t.facing=2;
          t.offset=TileEntityAutoWorkbench.partOffset(i,2,false);boundary.put(cx+t.offset[0],50+t.offset[1],cz+t.offset[2],t);edgeParts[i]=t;}
        TileEntityAutoWorkbench edgeMaster=edgeParts[13];check(edgeMaster.hasIntactStructure());edgeMaster.setOwner(new EntityPlayer());
        Target wrapTarget=new Target();boundary.put(cx+2*edgePort[0],50+edgePort[1],cz+2*edgePort[2],wrapTarget);
        edgeMaster.setInventorySlotContents(17,new ItemStack(product,5));edgeMaster.updateEntity();
        check(wrapTarget.value==null && edgeMaster.getStackInSlot(17).stackSize==5);

        BlueprintCraftingRecipe recipe=new BlueprintCraftingRecipe(); recipe.inputs=new Object[]{new ItemStack(ingredient,2)};recipe.output=new ItemStack(product,3);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        { // Redstone mode is checked on the controller and redstone port, persisted and reentrancy-safe.
        final World rw=new World();final TileEntityAutoWorkbench[] rp=create(rw,2,false);final TileEntityAutoWorkbench rm=rp[13];final EntityPlayer ru=new EntityPlayer();ru.worldObj=rw;
        rm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));rm.setInventorySlotContents(1,new ItemStack(ingredient,2));
        check(rm.selectRecipe(ru,0));check(rp[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);rm.updateEntity();check(rm.getProgress()==1);
        ru.edit=false;check(!rm.toggleRedstoneInverted(ru));ru.edit=true;
        int[] red=TileEntityAutoWorkbench.partOffset(TileEntityAutoWorkbench.REDSTONE_PORT,2,false);
        Protection.deniedPosition=World.key(10+red[0],50+red[1],10+red[2]);check(!rm.toggleRedstoneInverted(ru));Protection.deniedPosition=null;
        final int[] revoked={0};Protection.hook=new Runnable(){public void run(){if(++revoked[0]==3)Protection.deny=true;}};
        check(!rm.toggleRedstoneInverted(ru) && !rm.isRedstoneInverted());Protection.hook=null;Protection.deny=false;check(rm.canModifyInventory());
        final boolean[] guiNested={false};Protection.hook=new Runnable(){public void run(){guiNested[0]|=rm.canModifyInventoryForPlayer(ru);}};
        check(rm.canModifyInventoryForPlayer(ru));Protection.hook=null;check(!guiNested[0]);
        Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!rm.canModifyInventoryForPlayer(ru));Protection.hook=null;
        final boolean[] accessNested={false};Protection.hook=new Runnable(){public void run(){accessNested[0]|=rm.canAccessContainer(ru);}};
        check(rm.canAccessContainer(ru));Protection.hook=null;check(!accessNested[0]);
        ru.inventory.items[0]=new net.minecraft.item.ItemStack(new net.minecraft.item.Item(),2);
        Protection.hook=new Runnable(){public void run(){ru.getHeldItem().stackSize--;}};
        check(!rm.canAccessContainer(ru));Protection.hook=null;ru.inventory.items[0]=null;
check(rm.canModifyInventoryForPlayer(ru));
        Protection.hook=new Runnable(){public void run(){throw new IllegalStateException();}};check(!rm.toggleRedstoneInverted(ru));Protection.hook=null;check(rm.canModifyInventory());
        final boolean[] recursive={false};Protection.hook=new Runnable(){public void run(){recursive[0]|=rm.toggleRedstoneInverted(ru);}};
        check(rm.toggleRedstoneInverted(ru));Protection.hook=null;check(!recursive[0] && rm.isRedstoneInverted());
        rm.updateEntity();check(rm.getProgress()==1);rw.powered=true;rm.updateEntity();check(rm.getProgress()==2);
        NBTTagCompound rsave=new NBTTagCompound();rm.writeCustomNBT(rsave,false);World rloadWorld=new World();TileEntityAutoWorkbench[] rloadParts=create(rloadWorld,2,false);TileEntityAutoWorkbench rload=rloadParts[13];rload.readCustomNBT(rsave,false);
        check(rload.isRedstoneInverted());rloadParts[9].receiveEnergy(ForgeDirection.NORTH,256,false);rload.updateEntity();check(rload.getProgress()==2);
        rloadWorld.powered=true;rload.updateEntity();check(rload.getProgress()==3);
        NBTTagCompound rdesc=new NBTTagCompound();rload.writeCustomNBT(rdesc,true);World rcw=new World();rcw.isRemote=true;TileEntityAutoWorkbench rc=create(rcw,2,false)[13];rc.readCustomNBT(rdesc,true);check(rc.isRedstoneInverted());
        rsave.removeTag("workbenchRedstoneInverted");rload.readCustomNBT(rsave,false);check(!rload.isRedstoneInverted()); }
        { // Output mode checks GUI/port permissions, survives reload, and does not stop crafting.
        final World ow=new World();final TileEntityAutoWorkbench[] parts=create(ow,2,false);final TileEntityAutoWorkbench machine=parts[13];final EntityPlayer user=new EntityPlayer();user.worldObj=ow;user.openContainer=new Object();machine.setOwner(user);int ownerAssignments=Protection.ownerAssignments;machine.setOwner(new EntityPlayer());check(Protection.ownerAssignments==ownerAssignments);
        int[] out=TileEntityAutoWorkbench.partOffset(14,2,false);int px=10+out[0],py=50+out[1],pz=10+out[2];Target target=new Target();ow.put(px+out[0],py,pz+out[2],target);
        machine.setInventorySlotContents(17,new ItemStack(product,3));check(machine.isAutoOutputEnabled());
        Protection.deniedPosition=World.key(px,py,pz);check(!machine.toggleAutoOutput(user));Protection.deniedPosition=null;
        final Object screen=user.openContainer;Protection.hook=new Runnable(){public void run(){user.openContainer=null;}};
        check(!machine.toggleAutoOutput(user) && machine.isAutoOutputEnabled());Protection.hook=null;user.openContainer=screen;
        final int[] calls={0};Protection.hook=new Runnable(){public void run(){if(++calls[0]==2)Protection.deny=true;}};
        check(!machine.toggleAutoOutput(user) && machine.isAutoOutputEnabled());Protection.hook=null;Protection.deny=false;
        user.inventory.items[0]=new ItemStack(ingredient,1);Protection.hook=new Runnable(){public void run(){user.inventory.items[0]=new ItemStack(product,1);}};
        check(!machine.toggleAutoOutput(user) && machine.isAutoOutputEnabled());Protection.hook=null;user.inventory.items[0]=null;
        final boolean[] nested={false};Protection.hook=new Runnable(){public void run(){nested[0]|=machine.toggleAutoOutput(user);}};
        check(machine.toggleAutoOutput(user) && !nested[0] && !machine.isAutoOutputEnabled());Protection.hook=null;
        machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));machine.setInventorySlotContents(1,new ItemStack(ingredient,2));
        check(machine.selectRecipe(user,0) && parts[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        machine.updateEntity();check(target.value==null && machine.getStackInSlot(17).stackSize==3 && machine.getProgress()==1);
        NBTTagCompound saved=new NBTTagCompound();machine.writeCustomNBT(saved,false);World loadWorld=new World();TileEntityAutoWorkbench loaded=create(loadWorld,2,false)[13];loaded.readCustomNBT(saved,false);check(!loaded.isAutoOutputEnabled());
        saved.removeTag("workbenchAutoOutputDisabled");loaded.readCustomNBT(saved,false);check(loaded.isAutoOutputEnabled());
        check(machine.toggleAutoOutput(user));machine.updateEntity();check(target.value!=null && target.value.stackSize==3 && machine.getStackInSlot(17)==null);
        }
        { // RF export requires permissions, pauses work and resets after load.
        final World ew=new World();final TileEntityAutoWorkbench[] ep=create(ew,2,false);final TileEntityAutoWorkbench em=ep[13];final EntityPlayer eu=new EntityPlayer();eu.worldObj=ew;
        em.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));em.setInventorySlotContents(1,new ItemStack(ingredient,2));
        check(em.selectRecipe(eu,0) && ep[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        eu.edit=false;check(!em.toggleEnergyExport(eu));eu.edit=true;
        int[] port=TileEntityAutoWorkbench.partOffset(TileEntityAutoWorkbench.ENERGY_PORT,2,false);
        Protection.deniedPosition=World.key(10+port[0],50+port[1],10+port[2]);check(!em.toggleEnergyExport(eu));Protection.deniedPosition=null;
        final boolean[] nested={false};Protection.hook=new Runnable(){public void run(){nested[0]|=em.toggleEnergyExport(eu);}};
        check(em.toggleEnergyExport(eu));Protection.hook=null;check(!nested[0] && em.isEnergyExport());
        check(ep[9].receiveEnergy(ForgeDirection.NORTH,1,false)==0);em.updateEntity();check(em.getProgress()==0);
        check(ep[9].extractEnergy(ForgeDirection.NORTH,500,true)==256 && em.getStoredEnergy()==256);
        check(ep[9].extractEnergy(ForgeDirection.NORTH,100,false)==100 && em.getStoredEnergy()==156);
        check(ep[8].extractEnergy(ForgeDirection.NORTH,10,false)==0);
        NBTTagCompound save=new NBTTagCompound();em.writeCustomNBT(save,false);World loadWorld=new World();TileEntityAutoWorkbench[] load=create(loadWorld,2,false);load[13].readCustomNBT(save,false);
        check(!load[13].isEnergyExport() && load[9].extractEnergy(ForgeDirection.NORTH,1,false)==0);
        check(em.toggleEnergyExport(eu) && !em.isEnergyExport());em.updateEntity();check(em.getProgress()==1);
        }
        // Cover callbacks before process.tick(), when the recipe category is resolved.
        final ItemEngineersBlueprint originalBlueprint=IEContent.itemBlueprint;World lw=new World();final TileEntityAutoWorkbench[] lp=create(lw,2,false);
        final TileEntityAutoWorkbench lm=lp[13];final EntityPlayer lu=new EntityPlayer();lu.worldObj=lw;
        final boolean[] active={false}, failLookup={false};final int[] lookupCalls={0};
        IEContent.itemBlueprint=new ItemEngineersBlueprint(){public String[] getSubNames(){
            if(active[0]) {
                lookupCalls[0]++;int assignments=Protection.ownerAssignments;lm.setOwner(lu);check(Protection.ownerAssignments==assignments);lm.updateEntity();
                check(!lm.canModifyInventory() && !lm.selectRecipe(lu,-1) && !lm.cycleRecipe(lu,1) && !lm.chargeHeldItem(lu));
                check(lp[9].receiveEnergy(ForgeDirection.NORTH,1,false)==0 && !lm.isEmptyForDismantling());
                boolean blocked=false;try{lp[9].readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){blocked=true;}check(blocked);
            }
            if(failLookup[0])throw new IllegalStateException("broken category lookup");
            return super.getSubNames();
        }};
        BlueprintCraftingRecipe lookupRecipe=new BlueprintCraftingRecipe();lookupRecipe.inputs=new Object[]{new ItemStack(ingredient)};lookupRecipe.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{lookupRecipe};
        lm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));lm.setInventorySlotContents(1,new ItemStack(ingredient));
        check(lm.selectRecipe(lu,0) && lp[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        active[0]=true;lm.updateEntity();check(lookupCalls[0]>0 && lm.getProgress()==1 && lm.getStoredEnergy()==128);
        failLookup[0]=true;lm.updateEntity();check(lm.getProgress()==0 && lm.getStoredEnergy()==128 && lm.canModifyInventory());
        failLookup[0]=false;active[0]=false;lm.updateEntity();check(lm.getProgress()==1 && lm.getStoredEnergy()==0);
        IEContent.itemBlueprint=originalBlueprint;BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        // A category mapping that changes during selection must fail closed.
        World sw=new World();TileEntityAutoWorkbench sm=create(sw,2,false)[13];EntityPlayer su=new EntityPlayer();su.worldObj=sw;
        final int[] selectionReads={0};IEContent.itemBlueprint=new ItemEngineersBlueprint(){public String[] getSubNames(){selectionReads[0]++;return selectionReads[0]==1 ? new String[]{"bullet"} : new String[]{"other"};}};
        sm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
        check(!sm.selectRecipe(su,0) && selectionReads[0]==2 && sm.getSelectedRecipe()==-1);
        IEContent.itemBlueprint=originalBlueprint;
        // Adversarial permission callbacks during selection, for both direct and cycle paths.
        for(int scenario=0;scenario<7;scenario++) for(int cycle=0;cycle<2;cycle++) {
            final int mode=scenario;final World world=new World();final TileEntityAutoWorkbench[] parts=create(world,2,false);
            final TileEntityAutoWorkbench m=parts[13];final EntityPlayer player=new EntityPlayer();player.worldObj=world;
            final BlueprintCraftingRecipe selected=new BlueprintCraftingRecipe();selected.inputs=new Object[]{new ItemStack(ingredient)};selected.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{selected};m.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            final int[] calls={0};
            Protection.hook=new Runnable(){public void run(){
                calls[0]++;check(!m.canModifyInventory() && !m.selectRecipe(player,-1) && !m.cycleRecipe(player,1));
                m.updateEntity();check(parts[9].receiveEnergy(ForgeDirection.NORTH,1,false)==0 && !m.chargeHeldItem(player));
                check(m.decrStackSize(0,1)==null && !m.isEmptyForDismantling());
                boolean rejected=false;try{parts[9].readFromNBT(new NBTTagCompound());}catch(IllegalStateException expected){rejected=true;}check(rejected);
                if(mode==1 && calls[0]==2)Protection.deny=true;
                if(mode==2 && calls[0]==2)m.getStackInSlot(0).damage=1;
                if(mode==3)throw new IllegalStateException();
                if(mode==4 && calls[0]==2)selected.output.stackSize=2;
                if(mode==5 && calls[0]==2){int[] d=TileEntityAutoWorkbench.partOffset(0,2,false);world.unloaded.add(World.key(10+d[0],50+d[1],10+d[2]));}
                if(mode==6 && calls[0]==3)BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[0];
            }};
            boolean result=cycle==0 ? m.selectRecipe(player,0) : m.cycleRecipe(player,1);
            Protection.hook=null;Protection.deny=false;
            check(result==(mode==0) && m.getSelectedRecipe()==(mode==0?0:-1) && m.canModifyInventory());
        }
        // Closing the GUI or changing the held item during permission checks cancels selection.
        for(int scenario=0;scenario<3;scenario++) {
            final int mode=scenario;World world=new World();final TileEntityAutoWorkbench machine=create(world,2,false)[13];
            final EntityPlayer player=new EntityPlayer();player.worldObj=world;final Object gui=new Object();player.openContainer=gui;
            player.inventory.items[0]=new ItemStack(new Item(),2);
            BlueprintCraftingRecipe chosen=new BlueprintCraftingRecipe();chosen.inputs=new Object[]{new ItemStack(ingredient)};chosen.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{chosen};machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            Protection.hook=new Runnable(){public void run(){if(mode==0)player.openContainer=null;else if(mode==1)player.inventory.currentItem=1;else player.getHeldItem().stackSize--;}};
            check(!machine.selectRecipe(player,0,gui) && machine.getSelectedRecipe()==-1);Protection.hook=null;
        }
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        // Multi-input process sends bounded, detached render copies and reconstructs after reload.
        Item secondVisual=new Item();BlueprintCraftingRecipe multiRecipe=new BlueprintCraftingRecipe();
        multiRecipe.inputs=new Object[]{new ItemStack(ingredient,2),new ItemStack(secondVisual)};multiRecipe.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{multiRecipe};
        World multiWorld=new World();TileEntityAutoWorkbench[] multiParts=create(multiWorld,2,false);TileEntityAutoWorkbench multi=multiParts[13];EntityPlayer multiUser=new EntityPlayer();multiUser.worldObj=multiWorld;
        multi.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));multi.setInventorySlotContents(1,new ItemStack(ingredient,2));multi.setInventorySlotContents(2,new ItemStack(secondVisual));
        check(multi.selectRecipe(multiUser,0));multiParts[9].receiveEnergy(ForgeDirection.NORTH,256,false);multi.updateEntity();
        ItemStack[] multiItems=multi.getVisualItems();check(multiItems.length==2 && multiItems[0].getItem()==ingredient && multiItems[1].getItem()==secondVisual);
        multiItems[1].stackSize=30;check(multi.getVisualItems()[1].stackSize==1);
        NBTTagCompound multiPacket=new NBTTagCompound();multi.writeCustomNBT(multiPacket,true);check(multiPacket.hasKey("workbenchVisualExtra",9) && multiPacket.hasKey("workbenchVisualProduct",10));
        check(multi.getVisualProduct()!=null && multi.getVisualProduct().getItem()==product);ItemStack productPreview=multi.getVisualProduct();productPreview.stackSize=32;check(multi.getVisualProduct().stackSize==1);
        World multiClientWorld=new World();multiClientWorld.isRemote=true;TileEntityAutoWorkbench multiClient=create(multiClientWorld,2,false)[13];multiClient.readCustomNBT(multiPacket,true);
        check(multiClient.getVisualItems().length==2 && multiClient.getVisualItems()[1].getItem()==secondVisual && multiClient.getVisualProduct().getItem()==product);
        NBTTagCompound invalidProduct=(NBTTagCompound)multiPacket.copy();invalidProduct.getCompoundTag("workbenchVisualProduct").setInteger("size",0);multiClient.readCustomNBT(invalidProduct,true);check(multiClient.getVisualProduct()==null && multiClient.getVisualItems().length==2);
        invalidProduct.getCompoundTag("workbenchVisualProduct").setInteger("size",99);multiClient.readCustomNBT(invalidProduct,true);check(multiClient.getVisualProduct().stackSize==1);
        NBTTagCompound oversizedPacket=new NBTTagCompound();oversizedPacket.setTag("workbenchVisualItem",new ItemStack(ingredient).writeToNBT(new NBTTagCompound()));
        net.minecraft.nbt.NBTTagList tooMany=new net.minecraft.nbt.NBTTagList();for(int i=0;i<20;i++)tooMany.appendTag(new ItemStack(secondVisual).writeToNBT(new NBTTagCompound()));
        oversizedPacket.setTag("workbenchVisualExtra",tooMany);multiClient.readCustomNBT(oversizedPacket,true);check(multiClient.getVisualItems().length==16);
        NBTTagCompound malformedPacket=new NBTTagCompound();malformedPacket.setTag("workbenchVisualItem",new ItemStack(ingredient).writeToNBT(new NBTTagCompound()));
        net.minecraft.nbt.NBTTagList malformedExtra=new net.minecraft.nbt.NBTTagList();NBTTagCompound invalidItem=new ItemStack(secondVisual).writeToNBT(new NBTTagCompound());invalidItem.setInteger("size",0);malformedExtra.appendTag(invalidItem);
        malformedExtra.appendTag(new ItemStack(secondVisual,8).writeToNBT(new NBTTagCompound()));malformedPacket.setTag("workbenchVisualExtra",malformedExtra);multiClient.readCustomNBT(malformedPacket,true);
        check(multiClient.getVisualItems().length==2 && multiClient.getVisualItems()[1].stackSize==1);
        multiClient.readCustomNBT(multiPacket,true);
        NBTTagCompound multiDisk=new NBTTagCompound();multi.writeCustomNBT(multiDisk,false);check(!multiDisk.hasKey("workbenchVisualExtra") && !multiDisk.hasKey("workbenchVisualProduct"));
        World multiReloadWorld=new World();TileEntityAutoWorkbench multiReload=create(multiReloadWorld,2,false)[13];multiReload.readCustomNBT(multiDisk,false);check(multiReload.getVisualItems().length==0);
        multiReload.updateEntity();check(multiReload.getVisualItems().length==2 && multiReload.getVisualProduct().getItem()==product);
        multi.setInventorySlotContents(2,null);multi.updateEntity();check(multi.getVisualItems().length==0);multi.writeCustomNBT(multiPacket,true);check(!multiPacket.hasKey("workbenchVisualExtra") && !multiPacket.hasKey("workbenchVisualProduct"));
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe};
        // Visual timing is network-only: sync start/pause/reset and snapshot on chunk load.
        World vw=new World();TileEntityAutoWorkbench[] vp=create(vw,2,false);TileEntityAutoWorkbench vm=vp[13];
        EntityPlayer vu=new EntityPlayer();vu.worldObj=vw;int beforeBlueprint=vw.updates;
        vm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));check(vw.updates==beforeBlueprint+1);
        vm.setInventorySlotContents(1,new ItemStack(ingredient,2));check(vm.selectRecipe(vu,0));
        check(vp[9].receiveEnergy(ForgeDirection.NORTH,512,false)==256); // port limit
        int beforeAnimation=vw.updates;vm.updateEntity();check(vw.updates==beforeAnimation+1);
        NBTTagCompound visualPacket=new NBTTagCompound();vm.writeCustomNBT(visualPacket,true);
        check(visualPacket.getBoolean("workbenchVisualActive") && visualPacket.getInteger("workbenchVisualProgress")==1 && visualPacket.hasKey("workbenchVisualItem",10));
        ItemStack displayed=vm.getVisualItem();check(displayed!=null && displayed.getItem()==ingredient && displayed.stackSize==1);
        displayed.stackSize=50;check(vm.getVisualItem().stackSize==1 && vm.getStackInSlot(1).stackSize==2);
        World clientWorld=new World();clientWorld.isRemote=true;TileEntityAutoWorkbench client=create(clientWorld,2,false)[13];
        client.readCustomNBT(visualPacket,true);check(client.getVisualFrame(0)==1 && client.getVisualItem().getItem()==ingredient);client.updateEntity();check(client.getVisualFrame(0)==2);
        NBTTagCompound invalidVisual=(NBTTagCompound)visualPacket.copy();invalidVisual.getCompoundTag("workbenchVisualItem").setInteger("size",0);
        client.readCustomNBT(invalidVisual,true);check(client.getVisualItem()==null);
        invalidVisual.getCompoundTag("workbenchVisualItem").setInteger("size",99);client.readCustomNBT(invalidVisual,true);check(client.getVisualItem().stackSize==1);
        invalidVisual.getCompoundTag("workbenchVisualItem").setInteger("item",-12345);client.readCustomNBT(invalidVisual,true);check(client.getVisualItem()==null);
        client.readCustomNBT(visualPacket,true);client.updateEntity();
        vm.updateEntity();check(vw.updates==beforeAnimation+1); // regular progress sends no packet
        vw.powered=true;vm.updateEntity();NBTTagCompound pausedPacket=new NBTTagCompound();vm.writeCustomNBT(pausedPacket,true);
        check(!pausedPacket.getBoolean("workbenchVisualActive") && pausedPacket.getInteger("workbenchVisualProgress")==2 && pausedPacket.hasKey("workbenchVisualItem",10));
        client.readCustomNBT(pausedPacket,true);client.updateEntity();check(client.getVisualFrame(.5f)==2);
        NBTTagCompound disk=(NBTTagCompound)visualPacket.copy();vm.writeCustomNBT(disk,false);check(!disk.hasKey("workbenchVisualActive") && !disk.hasKey("workbenchVisualItem"));
        World diskWorld=new World();TileEntityAutoWorkbench diskTile=create(diskWorld,2,false)[13];diskTile.readCustomNBT(disk,false);
        check(diskTile.getVisualFrame(0)==0 && diskTile.getVisualItem()==null && diskTile.getProgress()==2);
        int beforeRestore=diskWorld.updates;diskTile.updateEntity();
        check(diskTile.getProgress()==2 && diskTile.getStoredEnergy()==0 && diskTile.getVisualItem().getItem()==ingredient && diskWorld.updates==beforeRestore+1);
        NBTTagCompound restoredVisual=new NBTTagCompound();diskTile.writeCustomNBT(restoredVisual,true);
        check(!restoredVisual.getBoolean("workbenchVisualActive") && restoredVisual.hasKey("workbenchVisualItem",10));
        client.readCustomNBT(restoredVisual,true);check(client.getVisualItem().getItem()==ingredient && client.getVisualFrame(.5f)==2);
        vw.powered=false;vm.updateEntity();check(vm.getProgress()==2); // no RF: remains paused
        vm.setInventorySlotContents(0,null);check(vw.updates>beforeAnimation+1);
        vm.updateEntity();check(vm.getProgress()==0 && vm.getVisualItem()==null);
        vm.writeCustomNBT(visualPacket,true);check(!visualPacket.hasKey("workbenchVisualItem"));
        // Network timing and blueprint visibility work from every oriented/mirrored controller.
        for(int facing=2;facing<=5;facing++) for(boolean mirror:new boolean[]{false,true}) {
            World serverWorld=new World();TileEntityAutoWorkbench[] sides=create(serverWorld,facing,mirror);TileEntityAutoWorkbench server=sides[13];
            EntityPlayer user=new EntityPlayer();user.worldObj=serverWorld;
            server.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));server.setInventorySlotContents(1,new ItemStack(ingredient,2));
            check(server.selectRecipe(user,0) && sides[9].receiveEnergy(ForgeDirection.NORTH,128,false)==128);server.updateEntity();
            NBTTagCompound description=new NBTTagCompound();server.writeCustomNBT(description,true);
            World remoteWorld=new World();remoteWorld.isRemote=true;TileEntityAutoWorkbench[] remoteParts=create(remoteWorld,facing,mirror);
            remoteParts[13].readCustomNBT(description,true);check(remoteParts[13].getVisualFrame(0)==1 && remoteParts[13].getStackInSlot(0)!=null);
            remoteParts[9].updateEntity();check(remoteParts[9].getVisualFrame(0)==0);
            int notified=serverWorld.updates;check(sides[9].decrStackSize(0,1)!=null && serverWorld.updates==notified+1);
            server.writeCustomNBT(description,true);remoteParts[13].readCustomNBT(description,true);check(remoteParts[13].getStackInSlot(0)==null);
        }
        // Item callbacks must not re-enter the tick, inventory API, recipe selection or RF port.
        World guardedWorld=new World(); final TileEntityAutoWorkbench[] guardedParts=create(guardedWorld,2,false);
        final TileEntityAutoWorkbench guardedMaster=guardedParts[13];final EntityPlayer guardedPlayer=new EntityPlayer();guardedPlayer.worldObj=guardedWorld;
        final int[] callbackCalls={0};
        final Item callbackItem=new Item(){public boolean hasContainerItem(ItemStack stack){
            callbackCalls[0]++;guardedMaster.updateEntity();
            check(!guardedMaster.canModifyInventory() && !guardedMaster.selectRecipe(guardedPlayer,-1));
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
        // Loading either a controller or a part during an item callback must fail
        // before super or any NBT field is changed, including description packets.
        for(int which=0;which<6;which++) {
            final int mode=which;World nw=new World();final TileEntityAutoWorkbench[] np=create(nw,2,false);
            final TileEntityAutoWorkbench nm=np[13];EntityPlayer npPlayer=new EntityPlayer();npPlayer.worldObj=nw;
            final boolean[] rejected={false};
            Item nbtItem=new Item(){public boolean hasContainerItem(ItemStack s){
                NBTTagCompound malicious=new NBTTagCompound();malicious.setInteger("facing",5);malicious.setInteger("Energy",10000);malicious.setInteger("x",999);
                try { if(mode>=4) np[mode==4?13:9].readFromNBT(malicious); else np[mode<2?13:9].readCustomNBT(malicious,(mode%2)==1); }
                catch(IllegalStateException expected){ rejected[0]=true; }
                return false;
            }};
            BlueprintCraftingRecipe nr=new BlueprintCraftingRecipe();nr.inputs=new Object[]{new ItemStack(nbtItem)};nr.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{nr};nm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));nm.setInventorySlotContents(1,new ItemStack(nbtItem));
            check(nm.selectRecipe(npPlayer,0) && np[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            nm.updateEntity();check(rejected[0] && nm.facing==2 && np[9].facing==2 && nm.xCoord==10 && np[9].xCoord!=999 && nm.hasIntactStructure() && nm.getProgress()==1 && nm.getStoredEnergy()==128 && nm.getStackInSlot(1)!=null);
            NBTTagCompound normal=new NBTTagCompound();nm.writeCustomNBT(normal,false);nm.readCustomNBT(normal,false);check(nm.getProgress()==1 && nm.getStoredEnergy()==128);
        }
        // An uncaught rejected load resets the process, and the guard is released.
        World ew=new World();final TileEntityAutoWorkbench[] ep=create(ew,2,false);final TileEntityAutoWorkbench em=ep[13];
        EntityPlayer eu=new EntityPlayer();eu.worldObj=ew;final boolean[] attackLoad={false};
        Item throwingItem=new Item(){public boolean hasContainerItem(ItemStack s){if(attackLoad[0])ep[9].readFromNBT(new NBTTagCompound());return false;}};
        BlueprintCraftingRecipe er=new BlueprintCraftingRecipe();er.inputs=new Object[]{new ItemStack(throwingItem)};er.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{er};em.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));em.setInventorySlotContents(1,new ItemStack(throwingItem));
        check(em.selectRecipe(eu,0) && ep[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);em.updateEntity();
        check(em.getProgress()==1 && em.getStoredEnergy()==128);attackLoad[0]=true;em.updateEntity();
        check(em.getProgress()==0 && em.getStoredEnergy()==128 && em.hasIntactStructure());
        attackLoad[0]=false;em.updateEntity();check(em.getProgress()==1 && em.getStoredEnergy()==0);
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
        // Mutating a recipe definition in-place during a callback is detected even
        // when the input still matches and the selected recipe object is unchanged.
        World rwc=new World();final TileEntityAutoWorkbench[] pcs=create(rwc,2,false);final TileEntityAutoWorkbench pcm=pcs[13];
        EntityPlayer pu=new EntityPlayer();pu.worldObj=rwc;final Object[] mutableInputs=new Object[1];
        Item changingDefinition=new Item(){public boolean hasContainerItem(ItemStack stack){((ItemStack)mutableInputs[0]).energy=1;return false;}};
        mutableInputs[0]=new ItemStack(changingDefinition);BlueprintCraftingRecipe pr=new BlueprintCraftingRecipe();pr.inputs=mutableInputs;pr.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{pr};pcm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));pcm.setInventorySlotContents(1,new ItemStack(changingDefinition));
        check(pcm.selectRecipe(pu,0) && pcs[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        pcm.updateEntity();check(pcm.getProgress()==0 && pcm.getStoredEnergy()==256 && pcm.getStackInSlot(17)==null);
        // Blueprint category mappings can change independently of the blueprint stack.
        World cw=new World();final TileEntityAutoWorkbench[] cs=create(cw,2,false);final TileEntityAutoWorkbench cm=cs[13];
        EntityPlayer cu=new EntityPlayer();cu.worldObj=cw;
        Item changingCategory=new Item(){public boolean hasContainerItem(ItemStack stack){ItemEngineersBlueprint.categories=new String[]{"other","bullet"};return false;}};
        BlueprintCraftingRecipe cr=new BlueprintCraftingRecipe();cr.inputs=new Object[]{new ItemStack(changingCategory)};cr.output=new ItemStack(product);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{cr};cm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));cm.setInventorySlotContents(1,new ItemStack(changingCategory));
        check(cm.selectRecipe(cu,0) && cs[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
        cm.updateEntity();check(cm.getProgress()==0 && cm.getStoredEnergy()==256 && cm.getStackInSlot(17)==null);
        ItemEngineersBlueprint.categories=new String[]{"bullet","other"};
        // Prefer a valid allocation with no container, avoiding a blocked full inventory.
        for(int mode=0;mode<3;mode++) {
            final int scenario=mode; World pw=new World();final TileEntityAutoWorkbench[] pp=create(pw,2,false);final TileEntityAutoWorkbench pm=pp[13];
            EntityPlayer user=new EntityPlayer();user.worldObj=pw;final Item empty=new Item();
            Item filled=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
            Item plain=new Item(){public boolean hasContainerItem(ItemStack s){if(scenario==2)pm.getStackInSlot(1).stackSize=1;return false;}};
            java.util.ArrayList<ItemStack> alternatives=new java.util.ArrayList<ItemStack>();alternatives.add(new ItemStack(filled));alternatives.add(new ItemStack(plain));
            BlueprintCraftingRecipe choice=new BlueprintCraftingRecipe();choice.inputs=new Object[]{alternatives};choice.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{choice};pm.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));pm.setInventorySlotContents(1,new ItemStack(filled,2));
            if(scenario!=1)pm.setInventorySlotContents(2,new ItemStack(plain,2));
            if(scenario==0)for(int i=3;i<=16;i++)pm.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(pm.selectRecipe(user,0));for(int i=0;i<90;i++)check(pp[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            if(scenario==0){
                pm.updateEntity();check(pm.getVisualItem()!=null && pm.getVisualItem().getItem()==plain);
                for(int i=1;i<180;i++)pm.updateEntity();
                check(pm.getVisualItem()==null && pm.getStoredEnergy()==0 && pm.getProgress()==0 && pm.getStackInSlot(1).stackSize==2 && pm.getStackInSlot(2).stackSize==1 && pm.getStackInSlot(17).getItem()==product);
            } else if(scenario==1){
                pm.updateEntity();pm.updateEntity();check(pm.getProgress()==2 && pm.getStoredEnergy()==22784 && pm.getVisualItem().getItem()==filled);
                pm.setInventorySlotContents(2,new ItemStack(plain,2));pm.updateEntity();
                check(pm.getProgress()==1 && pm.getStoredEnergy()==22656 && pm.getStackInSlot(1).stackSize==2 && pm.getVisualItem().getItem()==plain);
            } else {
                pm.updateEntity();check(pm.getProgress()==0 && pm.getStoredEnergy()==23040 && pm.getStackInSlot(17)==null && pm.getVisualItem()==null);
            }
        }
        // Do not charge a new process when its only plan cannot fit its container.
        {
            World bw=new World();TileEntityAutoWorkbench[] bp=create(bw,2,false);TileEntityAutoWorkbench machine=bp[13];
            EntityPlayer user=new EntityPlayer();user.worldObj=bw;final Item empty=new Item();
            Item filled=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
            BlueprintCraftingRecipe r=new BlueprintCraftingRecipe();r.inputs=new Object[]{new ItemStack(filled)};r.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{r};machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            machine.setInventorySlotContents(1,new ItemStack(filled,2));for(int i=2;i<=16;i++)machine.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(machine.selectRecipe(user,0));check(bp[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            machine.updateEntity();check(machine.getProgress()==0 && machine.getStoredEnergy()==256 && machine.getStackInSlot(1).stackSize==2);
            machine.setInventorySlotContents(2,null);machine.updateEntity();check(machine.getProgress()==1 && machine.getStoredEnergy()==128);
        }
        // Choose the viable original allocation before charging, and keep it after reload.
        {
            World altWorld=new World();TileEntityAutoWorkbench[] parts2=create(altWorld,2,false);TileEntityAutoWorkbench machine=parts2[13];
            EntityPlayer player2=new EntityPlayer();player2.worldObj=altWorld;
            final Item goodRemainder=new Item(),badRemainder=new Item();
            Item large=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(goodRemainder);}};
            Item small=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(badRemainder);}};
            java.util.ArrayList<ItemStack> choices=new java.util.ArrayList<ItemStack>();choices.add(new ItemStack(large));choices.add(new ItemStack(small));
            BlueprintCraftingRecipe recipe2=new BlueprintCraftingRecipe();recipe2.inputs=new Object[]{choices};recipe2.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe2};machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            machine.setInventorySlotContents(1,new ItemStack(large,3));machine.setInventorySlotContents(2,new ItemStack(small,2));machine.setInventorySlotContents(3,new ItemStack(goodRemainder,63));
            for(int i=4;i<=16;i++)machine.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(machine.selectRecipe(player2,0));for(int i=0;i<90;i++)check(parts2[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            machine.updateEntity();check(machine.getProgress()==1 && machine.getVisualItem().getItem()==large);
            NBTTagCompound savedAlt=new NBTTagCompound();machine.writeCustomNBT(savedAlt,false);
            World reloadedWorld=new World();TileEntityAutoWorkbench[] reloadedParts=create(reloadedWorld,2,false);
            TileEntityAutoWorkbench reloaded=reloadedParts[13];reloaded.readCustomNBT(savedAlt,false);
            check(reloaded.getProgress()==1);for(int i=1;i<180;i++)reloaded.updateEntity();
            check(reloaded.getStackInSlot(1).stackSize==2 && reloaded.getStackInSlot(2).stackSize==2 && reloaded.getStackInSlot(3).stackSize==64 && reloaded.getStackInSlot(17).getItem()==product);
        }
        // If the selected remainder changes later, never consume an untracked alternative.
        {
            World world=new World();TileEntityAutoWorkbench[] parts2=create(world,2,false);TileEntityAutoWorkbench machine=parts2[13];
            EntityPlayer player2=new EntityPlayer();player2.worldObj=world;final Item fits=new Item(),blocked=new Item();final boolean[] changed={false};
            Item large=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(changed[0]?blocked:fits);}};
            Item small=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(changed[0]?fits:blocked);}};
            java.util.ArrayList<ItemStack> choices=new java.util.ArrayList<ItemStack>();choices.add(new ItemStack(large));choices.add(new ItemStack(small));
            BlueprintCraftingRecipe chosen=new BlueprintCraftingRecipe();chosen.inputs=new Object[]{choices};chosen.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{chosen};machine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            machine.setInventorySlotContents(1,new ItemStack(large,3));machine.setInventorySlotContents(2,new ItemStack(small,2));machine.setInventorySlotContents(3,new ItemStack(fits,63));
            for(int i=4;i<=16;i++)machine.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(machine.selectRecipe(player2,0));for(int i=0;i<90;i++)parts2[9].receiveEnergy(ForgeDirection.NORTH,256,false);
            for(int i=0;i<179;i++)machine.updateEntity();check(machine.getProgress()==179 && machine.getVisualItem().getItem()==large);
            changed[0]=true;machine.updateEntity();
            check(machine.getProgress()==179 && machine.getStoredEnergy()==128 && machine.getStackInSlot(1).stackSize==3 && machine.getStackInSlot(2).stackSize==2 && machine.getStackInSlot(17)==null);
        }
        // When container-free inputs are impossible, consume a smaller stack to free its slot.
        {
            World compactWorld=new World();TileEntityAutoWorkbench[] compactParts=create(compactWorld,2,false);
            TileEntityAutoWorkbench compactMachine=compactParts[13];EntityPlayer compactPlayer=new EntityPlayer();compactPlayer.worldObj=compactWorld;
            final Item empty=new Item();Item filled=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(empty);}};
            BlueprintCraftingRecipe compactRecipe=new BlueprintCraftingRecipe();compactRecipe.inputs=new Object[]{new ItemStack(filled,2)};compactRecipe.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{compactRecipe};compactMachine.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            compactMachine.setInventorySlotContents(1,new ItemStack(filled,3));compactMachine.setInventorySlotContents(2,new ItemStack(filled,2));
            for(int i=3;i<=16;i++)compactMachine.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(compactMachine.selectRecipe(compactPlayer,0));for(int i=0;i<90;i++)check(compactParts[9].receiveEnergy(ForgeDirection.NORTH,256,false)==256);
            for(int i=0;i<180;i++)compactMachine.updateEntity();
            check(compactMachine.getStackInSlot(1).stackSize==3 && compactMachine.getStackInSlot(2).getItem()==empty
                    && compactMachine.getStackInSlot(2).stackSize==2 && compactMachine.getStackInSlot(17).getItem()==product);
        }
        // Both choices have containers: skip the blocked first allocation and persist the alternative.
        {
            World w=new World();TileEntityAutoWorkbench[] parts=create(w,2,false);TileEntityAutoWorkbench m=parts[13];
            EntityPlayer player=new EntityPlayer();player.worldObj=w;final Item good=new Item(),bad=new Item();
            Item first=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(bad);}};
            Item second=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(good);}};
            java.util.ArrayList<ItemStack> alternatives=new java.util.ArrayList<ItemStack>();alternatives.add(new ItemStack(first));alternatives.add(new ItemStack(second));
            BlueprintCraftingRecipe r=new BlueprintCraftingRecipe();r.inputs=new Object[]{alternatives};r.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{r};m.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            m.setInventorySlotContents(1,new ItemStack(first,2));m.setInventorySlotContents(2,new ItemStack(second,2));m.setInventorySlotContents(3,new ItemStack(good,63));
            for(int i=4;i<=16;i++)m.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(m.selectRecipe(player,0));for(int i=0;i<90;i++)parts[9].receiveEnergy(ForgeDirection.NORTH,256,false);
            m.updateEntity();check(m.getProgress()==1 && m.getVisualItem().getItem()==second);
            NBTTagCompound saved=new NBTTagCompound();m.writeCustomNBT(saved,false);
            World reloadWorld=new World();TileEntityAutoWorkbench[] reloadParts=create(reloadWorld,2,false);TileEntityAutoWorkbench reload=reloadParts[13];reload.readCustomNBT(saved,false);
            for(int i=1;i<180;i++)reload.updateEntity();
            check(reload.getStackInSlot(1).stackSize==2 && reload.getStackInSlot(2).stackSize==1 && reload.getStackInSlot(3).stackSize==64 && reload.getStackInSlot(17).getItem()==product);
        }
        // Two blocked alternatives require excluding both slots; the paid plan survives reload.
        {
            World w=new World();TileEntityAutoWorkbench[] parts=create(w,2,false);TileEntityAutoWorkbench m=parts[13];
            EntityPlayer player=new EntityPlayer();player.worldObj=w;final Item good=new Item(),bad=new Item();
            Item first=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(bad);}};
            Item second=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(good);}};
            java.util.ArrayList<ItemStack> options=new java.util.ArrayList<ItemStack>();options.add(new ItemStack(first));options.add(new ItemStack(second));
            BlueprintCraftingRecipe r=new BlueprintCraftingRecipe();r.inputs=new Object[]{options};r.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{r};m.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            m.setInventorySlotContents(1,new ItemStack(first,2));m.setInventorySlotContents(2,new ItemStack(first,2));
            m.setInventorySlotContents(3,new ItemStack(second,2));m.setInventorySlotContents(4,new ItemStack(good,63));
            for(int i=5;i<=16;i++)m.setInventorySlotContents(i,new ItemStack(new Item(),64));
            check(m.selectRecipe(player,0));for(int i=0;i<90;i++)parts[9].receiveEnergy(ForgeDirection.NORTH,256,false);
            m.updateEntity();check(m.getProgress()==1 && m.getVisualItem().getItem()==second);
            NBTTagCompound saved=new NBTTagCompound();m.writeCustomNBT(saved,false);
            World reloadWorld=new World();TileEntityAutoWorkbench[] reloadParts=create(reloadWorld,2,false);TileEntityAutoWorkbench reload=reloadParts[13];reload.readCustomNBT(saved,false);
            for(int i=1;i<180;i++)reload.updateEntity();
            check(reload.getStackInSlot(1).stackSize==2 && reload.getStackInSlot(2).stackSize==2 && reload.getStackInSlot(3).stackSize==1 && reload.getStackInSlot(4).stackSize==64 && reload.getStackInSlot(17).getItem()==product);
        }
        // Non-ingredient fillers must not exhaust the bounded pair search.
        {
            World w=new World();TileEntityAutoWorkbench[] parts=create(w,2,false);TileEntityAutoWorkbench m=parts[13];
            EntityPlayer player=new EntityPlayer();player.worldObj=w;final Item good=new Item(),bad=new Item();
            Item first=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(bad);}};
            Item second=new Item(){public boolean hasContainerItem(ItemStack s){return true;}public ItemStack getContainerItem(ItemStack s){return new ItemStack(good);}};
            java.util.ArrayList<ItemStack> options=new java.util.ArrayList<ItemStack>();options.add(new ItemStack(first));options.add(new ItemStack(second));
            BlueprintCraftingRecipe r=new BlueprintCraftingRecipe();r.inputs=new Object[]{options};r.output=new ItemStack(product);
            BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{r};m.setInventorySlotContents(0,new ItemStack(IEContent.itemBlueprint));
            for(int i=1;i<=16;i++)m.setInventorySlotContents(i,new ItemStack(new Item(),64));
            m.setInventorySlotContents(2,new ItemStack(first,2));m.setInventorySlotContents(4,new ItemStack(first,2));
            m.setInventorySlotContents(5,new ItemStack(second,2));m.setInventorySlotContents(6,new ItemStack(good,63));
            check(m.selectRecipe(player,0));for(int i=0;i<90;i++)parts[9].receiveEnergy(ForgeDirection.NORTH,256,false);
            m.updateEntity();check(m.getProgress()==1 && m.getVisualItem().getItem()==second);
            NBTTagCompound saved=new NBTTagCompound();m.writeCustomNBT(saved,false);
            World reloadWorld=new World();TileEntityAutoWorkbench[] reloadParts=create(reloadWorld,2,false);TileEntityAutoWorkbench reload=reloadParts[13];reload.readCustomNBT(saved,false);
            for(int i=1;i<180;i++)reload.updateEntity();
            check(reload.getStackInSlot(2).stackSize==2 && reload.getStackInSlot(4).stackSize==2 && reload.getStackInSlot(5).stackSize==1 && reload.getStackInSlot(6).stackSize==64 && reload.getStackInSlot(17).getItem()==product);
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
            if(mode==0) {
                for(int i=0;i<179;i++)rm.updateEntity();
                check(rm.getProgress()==179 && rm.getStoredEnergy()==128 && callbacks[0]==1);
                rm.updateEntity();check(callbacks[0]==2 && rm.getStoredEnergy()==0);
                check(rm.getProgress()==0 && rm.getStackInSlot(1).stackSize==1 && rm.getStackInSlot(2).getItem()==empty && rm.getStackInSlot(17).getItem()==product);
            } else if(mode==1) {
                rm.updateEntity();check(rm.getProgress()==0 && rm.getStoredEnergy()==23040 && callbacks[0]==1 && rm.getStackInSlot(1).stackSize==2);
                check(rp[9].canExtractItem(2,rp[9].getStackInSlot(2),0));check(rp[9].decrStackSize(2,1)!=null);
                for(int i=0;i<180;i++)rm.updateEntity();
                check(rm.getProgress()==0 && rm.getStoredEnergy()==0 && callbacks[0]==3 && rm.getStackInSlot(2).getItem()==empty && rm.getStackInSlot(17).getItem()==product);
            } else if(mode==2) {
                rm.updateEntity();check(callbacks[0]==1 && rm.getProgress()==0 && rm.getStoredEnergy()==23040 && rm.getStackInSlot(1).stackSize==2 && rm.getStackInSlot(17)==null);
            } else {
                rm.updateEntity();check(callbacks[0]==1 && rm.getProgress()==0 && rm.getStoredEnergy()==23040 && rm.getStackInSlot(1).stackSize==3 && rm.getStackInSlot(17)==null);
            }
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
            check(!m.isItemValidForSlot(1,new ItemStack((Item)null)) && !m.isItemValidForSlot(1,new ItemStack(ingredient,0)));

            for(int side:new int[]{-1,6,100})check(parts[9].getAccessibleSlotsFromSide(side).length==0 && !parts[9].canInsertItem(1,new ItemStack(ingredient),side) && !parts[14].canExtractItem(17,null,side));
            w.isRemote=true;check(!parts[9].canInsertItem(1,new ItemStack(ingredient),0) && !parts[14].canExtractItem(17,null,0));w.isRemote=false;

            for(int side=0;side<6;side++) {
                int[] slots=parts[9].getAccessibleSlotsFromSide(side); check(slots.length==16 && slots[0]==1 && slots[15]==16);
                check(parts[9].canExtractItem(1,m.getStackInSlot(1),side) && parts[9].canExtractItem(16,null,side));
                check(!parts[9].canExtractItem(0,null,side) && !parts[9].canExtractItem(17,null,side));
                check(parts[14].canExtractItem(17,null,side) && !parts[14].canExtractItem(1,null,side));
                check(!parts[0].canExtractItem(1,null,side));
            }
            int[] missingPort=TileEntityAutoWorkbench.partOffset(0,facing,mirror);
            w.unloaded.add(World.key(10+missingPort[0],50+missingPort[1],10+missingPort[2]));
            check(!parts[9].canExtractItem(1,m.getStackInSlot(1),0) && !parts[14].canExtractItem(17,null,0) && !parts[9].canInsertItem(1,new ItemStack(ingredient),0));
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
                        check(!restored.canModifyInventory() && restored.getStackInSlotOnClosing(17)==null && !restored.selectRecipe(player,-1));
                        boolean blocked=false;try { newParts[9].readCustomNBT(new NBTTagCompound(),false); } catch(IllegalStateException expected) { blocked=true; }
                        check(blocked && restored.hasIntactStructure());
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
            Target target=new Target(); target.machine=outputMaster; target.part=outputParts[9]; target.player=player; outputWorld.put(tx,ty,tz,target);
            outputMaster.setInventorySlotContents(17,new ItemStack(product,20)); outputMaster.updateEntity();
            check(target.value==null && outputMaster.getStackInSlot(17).stackSize==20);
            player.worldObj=outputWorld; outputMaster.setOwner(player);
            Protection.deniedPosition=World.key(tx,ty,tz); outputMaster.updateEntity(); check(target.value==null);
            Protection.deniedPosition=World.key(px,py,pz); outputMaster.updateEntity(); check(target.value==null);
            Protection.deniedPosition=null; outputWorld.unloaded.add(World.key(tx,ty,tz)); outputMaster.updateEntity(); check(target.value==null);
            outputWorld.unloaded.clear();
            final int[] safetyCalls={0};
            Protection.hook=new Runnable(){public void run(){safetyCalls[0]++;outputWorld.unloaded.add(World.key(tx,ty,tz));}};
            outputMaster.updateEntity();check(safetyCalls[0]==1 && target.value==null && outputMaster.getStackInSlot(17).stackSize==20);
            Protection.hook=null;outputWorld.unloaded.clear();safetyCalls[0]=0;
            Protection.hook=new Runnable(){public void run(){if(++safetyCalls[0]==2)outputWorld.put(tx,ty,tz,new Target());}};
            outputMaster.updateEntity();check(safetyCalls[0]==2 && target.value==null && outputMaster.getStackInSlot(17).stackSize==20);
            Protection.hook=null;outputWorld.put(tx,ty,tz,target);
            final int[] calls={0}; final ItemStack live=outputMaster.getStackInSlot(17);
            Protection.hook=new Runnable(){public void run(){if(++calls[0]==5)live.stackSize--;}};
            outputMaster.updateEntity();Protection.hook=null;
            check(calls[0]>=5 && target.value==null && outputMaster.getStackInSlot(17).stackSize==19);
            outputMaster.setInventorySlotContents(17,new ItemStack(product,20));
            target.reenter=true; outputMaster.updateEntity();
            int expectedSide=out[0]>0 ? 4 : out[0]<0 ? 5 : out[2]>0 ? 2 : 3;
            check(target.value.stackSize==16 && outputMaster.getStackInSlot(17).stackSize==4 && target.insertedSide==expectedSide && target.guarded && target.nbtGuarded && outputMaster.hasIntactStructure());
            outputMaster.updateEntity(); check(target.value.stackSize==20 && outputMaster.getStackInSlot(17)==null);
            target.value=null; target.guarded=false; outputMaster.setInventorySlotContents(17,new ItemStack(product,16));
            outputMaster.updateEntity(); check(target.guarded && outputMaster.isEmptyForDismantling() && target.value.stackSize==16);
            target.value=null; target.fail=true; target.reenter=false; outputMaster.setInventorySlotContents(17,new ItemStack(product,20));
            outputMaster.updateEntity(); // receiver wrote and threw; do not refund or crash the tick
            check(target.value.stackSize==16 && outputMaster.getStackInSlot(17).stackSize==4);
            target.fail=false; outputMaster.updateEntity(); check(target.value.stackSize==20 && outputMaster.getStackInSlot(17)==null);
        }
    }
}
