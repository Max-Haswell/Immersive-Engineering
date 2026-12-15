package blusunrize.immersiveengineering.common.blocks.metal;

import java.util.List;
import java.util.ArrayList;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.Config;
import blusunrize.immersiveengineering.common.entities.EntityTurretShot;
import blusunrize.immersiveengineering.common.blocks.TileEntityIEBase;
import blusunrize.immersiveengineering.common.blocks.turret.TurretTargetRules;
import blusunrize.immersiveengineering.common.blocks.turret.TurretVisualAim;
import blusunrize.immersiveengineering.common.util.Utils;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import com.gamerforea.immersiveengineering.Protection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

/** Creative-only, opt-in, stationary test turret. Never targets players or tamed animals; animal targeting is opt-in. */
public final class TileEntityGunTurretPrototype extends TileEntityIEBase implements ISidedInventory, IEnergyHandler, TwoBlockMachinePart
{
    private final TwoBlockMachineLinkStorage linkStorage=new TwoBlockMachineLinkStorage();
    /** Includes invalid and future tags: they must never be mistaken for legacy data. */
    public boolean hasTwoBlockMachineData(){return linkStorage.hasData();}
    /** Optional future link; absence retains legacy single-block behaviour. */
    @Override public TwoBlockMachineLink getTwoBlockMachineLink()
    {return linkStorage.get(xCoord,yCoord,zCoord,worldObj==null?256:worldObj.getActualHeight(),false,1);}

    private static final int CHARGE_TICKS=5, COOLDOWN_TICKS=5;
    private static final int[] INPUT={0}, OUTPUT={0,1}, NONE={};
    private static final class GunDamage extends DamageSource { GunDamage(){super("ieTurretPrototype");} }
    private final EnergyStorage energy=new EnergyStorage(16000,256,16000);
    private final Protection.TileOwner owner=new Protection.TileOwner(this);
    private ItemStack[] inventory=new ItemStack[2];
    private boolean enabled,export,firing,shortRange,redstoneInverted,whitelist,autoOutput,attackAnimals,attackNeutrals;
    private final List<String> targetNames=new ArrayList<String>();
    private final List<Boolean> targetIds=new ArrayList<Boolean>();
    public static final int MAX_TARGET_NAMES=16, MAX_TARGET_NAME_LENGTH=32;
    private EntityLivingBase chargingTarget;
    private ItemStack chargingAmmo,chargingCasings;
    private int chargeTicks,cooldownTicks,aimX,aimY,aimZ,chargingCost,chargingRange,scanCursor;
    private static int shotCost(){return Math.max(1,Math.min(16000,Config.getInt("gun_turret_shot_rf")));}
    private static int idleCost(){return Math.max(0,Math.min(256,Config.getInt("gun_turret_idle_rf")));}
    private static float projectileDamage(int ammunition,boolean fragment)
    {
        String type=ammunition==2?"casull":ammunition==3?"armor_piercing":ammunition==4?"buckshot":ammunition==6?"dragon":ammunition==7?"homing":ammunition==8?(fragment?"wolfpack_part":"wolfpack"):"silver";
        double value=Config.getDouble("gun_turret_damage_"+type);
        if(Double.isNaN(value) || Double.isInfinite(value))value=ammunition==4 || (ammunition==8 && fragment)?2:4;
        return (float)Math.max(0,Math.min(2048,value));
    }
    private boolean aimActive,clientAimActive;
    private long projectileEpoch;
    public long getProjectileEpoch(){return projectileEpoch;}
    public boolean isProjectileCurrent(long epoch)
    {return projectileEpoch==epoch && worldObj!=null && !worldObj.isRemote && enabled && !export && owner.hasOwner()
            && worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this && isPowered();}
    private int clientAimX,clientAimY,clientAimZ;
    private int traceSequence,traceLifetime,traceX,traceY,traceZ;
    private int clientTraceSequence,clientTraceTicks,clientTraceX,clientTraceY,clientTraceZ;
    private int shotSequence,shotLifetime,clientShotSequence,clientRecoilTicks;
    /** Client-only transient visual; does not control the server's shot or cooldown. */
    public int getClientRecoilTicks(){return clientRecoilTicks;}
    public int getClientTraceTicks(){return clientTraceTicks;}
    private float visualYaw,previousVisualYaw,visualPitch,previousVisualPitch;
    public boolean hasClientAim(){return clientAimActive || clientTraceTicks>0;}
    public float getVisualYaw(float partial){return TurretVisualAim.interpolate(previousVisualYaw,visualYaw,partial);}
    public float getVisualPitch(float partial){return TurretVisualAim.interpolate(previousVisualPitch,visualPitch,partial);}
    private void updateClientAim()
    {
        previousVisualYaw=visualYaw;previousVisualPitch=visualPitch;
        boolean tracking=hasClientAim();
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        float idleYaw=link==null?0:link.facing()==TwoBlockMachineLayout.SOUTH?180:
                link.facing()==TwoBlockMachineLayout.WEST?90:link.facing()==TwoBlockMachineLayout.EAST?-90:0;
        float yaw=tracking?TurretVisualAim.yaw(getClientAimX(),getClientAimZ()):idleYaw;
        float pitch=tracking?TurretVisualAim.pitch(getClientAimX(),getClientAimY(),getClientAimZ()):0;
        visualYaw=TurretVisualAim.step(visualYaw,yaw,tracking);
        visualPitch=TurretVisualAim.step(visualPitch,pitch,tracking);
    }
    public boolean isClientTracking(){return clientAimActive;}
    public double getClientAimX(){return (clientAimActive?clientAimX:clientTraceX)/256.0;}
    public double getClientAimY(){return (clientAimActive?clientAimY:clientTraceY)/256.0;}
    public double getClientAimZ(){return (clientAimActive?clientAimZ:clientTraceZ)/256.0;}
    @Override public AxisAlignedBB getRenderBoundingBox()
    {
        // The full linked model rotates outside its two cells; include its entire motion envelope.
        double minX=(double)xCoord-2,minY=(double)yCoord-1,minZ=(double)zCoord-2;
        double maxX=(double)xCoord+3,maxY=(double)yCoord+3,maxZ=(double)zCoord+3;
        if(clientTraceTicks>0)
        {
            double x=xCoord+.5+getClientTraceX(),y=yCoord+.5+getClientTraceY(),z=zCoord+.5+getClientTraceZ();
            minX=Math.min(minX,x-.25);minY=Math.min(minY,y-.25);minZ=Math.min(minZ,z-.25);
            maxX=Math.max(maxX,x+.25);maxY=Math.max(maxY,y+.25);maxZ=Math.max(maxZ,z+.25);
        }
        return AxisAlignedBB.getBoundingBox(minX,minY,minZ,maxX,maxY,maxZ);
    }
    public double getClientTraceX(){return clientTraceX/256.0;}
    public double getClientTraceY(){return clientTraceY/256.0;}
    public double getClientTraceZ(){return clientTraceZ/256.0;}
    private void updateAim(EntityLivingBase target)
    {
        boolean active=target!=null;int x=0,y=0,z=0;
        if(active){x=(int)Math.round((target.posX-(xCoord+.5))*256);y=(int)Math.round((target.posY+target.height*.5-(yCoord+.5))*256);z=(int)Math.round((target.posZ-(zCoord+.5))*256);}
        if(aimActive!=active || (active && (x!=aimX || y!=aimY || z!=aimZ)))
        {
            aimActive=active;aimX=x;aimY=y;aimZ=z;
            if(worldObj!=null && !worldObj.isRemote && worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this)
                worldObj.markBlockForUpdate(xCoord,yCoord,zCoord);
        }
    }
    private void cancelCharge(){chargingTarget=null;chargingAmmo=null;chargingCasings=null;chargingCost=0;chargingRange=0;chargeTicks=0;updateAim(null);}
    private boolean chargeInventoryUnchanged()
    {return ItemStack.areItemStacksEqual(chargingAmmo,inventory[0]) && ItemStack.areItemStacksEqual(chargingCasings,inventory[1]);}
    public boolean hasOwner(){return owner.hasOwner();}
    public void setOwner(EntityPlayer player){if(firing || player==null || owner.hasOwner())return;projectileEpoch++;owner.setRealPlayer(player);cancelCharge();markDirty();}
    /** Access for the prototype GUI. Never trust client-side authorization on the server. */
    public boolean canAccessGui(EntityPlayer player)
    {
        if (firing || player==null || worldObj==null) return false;
        if (worldObj.isRemote)
            return player.worldObj==worldObj && worldObj.blockExists(xCoord,yCoord,zCoord)
                    && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this && player.getDistanceSq(xCoord+.5,yCoord+.5,zCoord+.5)<=64;
        firing=true;
        try { return canManage(player); }
        catch (RuntimeException failure) { return false; }
        finally { firing=false; }
    }
    public int getGuiCharge(){return chargeTicks;}
    public int getGuiCooldown(){return cooldownTicks;}
    public void setClientGuiCharge(int value){if(worldObj!=null && worldObj.isRemote)chargeTicks=Math.max(0,Math.min(CHARGE_TICKS,value));}
    public void setClientGuiCooldown(int value){if(worldObj!=null && worldObj.isRemote)cooldownTicks=Math.max(0,Math.min(COOLDOWN_TICKS,value));}
    public int getGuiEnergy(){return energy.getEnergyStored();}
    public void setClientGuiEnergy(int value){if(worldObj!=null && worldObj.isRemote)energy.setEnergyStored(Math.max(0,Math.min(16000,value)));}
    public void setClientGuiFlags(int flags)
    {
        if(worldObj!=null && worldObj.isRemote){enabled=(flags&1)!=0;export=(flags&2)!=0;shortRange=(flags&4)!=0;redstoneInverted=(flags&8)!=0;whitelist=(flags&16)!=0;autoOutput=(flags&32)!=0;attackAnimals=(flags&64)!=0;attackNeutrals=(flags&128)!=0;}
    }
    public int getGuiFlags(){return (enabled?1:0)|(export?2:0)|(shortRange?4:0)|(redstoneInverted?8:0)|(whitelist?16:0)|(autoOutput?32:0)|(attackAnimals?64:0)|(attackNeutrals?128:0);}
    public boolean isAutoOutput(){return autoOutput;}
    public boolean toggleAutoOutput(EntityPlayer player) { return toggleAutoOutput(player,null); }
    public boolean toggleAutoOutput(EntityPlayer player,Object container)
    {
        if(firing)return false;firing=true;
        try{if(!canManage(player) || (container!=null && player.openContainer!=container))return false;autoOutput=!autoOutput;markDirty();return true;}
        catch(RuntimeException failure){return false;}finally{firing=false;}
    }
    public boolean isAttackAnimals(){return attackAnimals;}
    /** Disabled by default, changed only through an authorized, open GUI while stopped. */
    public boolean toggleAttackAnimals(EntityPlayer player,Object container)
    {
        if(firing || enabled || player==null || container==null || player.openContainer!=container)return false;firing=true;
        try{if(!canManage(player) || enabled || player.openContainer!=container)return false;attackAnimals=!attackAnimals;markDirty();return true;}
        catch(RuntimeException failure){return false;}finally{firing=false;}
    }
    public boolean isAttackNeutrals(){return attackNeutrals;}
    public boolean toggleAttackNeutrals(EntityPlayer player,Object container)
    {
        if(firing || enabled || player==null || container==null || player.openContainer!=container)return false;firing=true;
        try{if(!canManage(player) || enabled || player.openContainer!=container)return false;attackNeutrals=!attackNeutrals;markDirty();return true;}
        catch(RuntimeException failure){return false;}finally{firing=false;}
    }
    private boolean targetCategoryAllowed(EntityLivingBase target)
    {
        if(target==null || target instanceof EntityPlayer || isTamed(target))return false;
        // Ownable creatures may belong to offline players, even when getOwner() is null.
        if(target instanceof net.minecraft.entity.IEntityOwnable)return false;
        if(target instanceof net.minecraft.entity.passive.EntityAnimal)return attackAnimals;
        return target instanceof IMob || attackNeutrals;
    }
    public boolean isWhitelist(){return whitelist;}
    public String[] getTargetNames(){return targetNames.toArray(new String[targetNames.size()]);}
    private static boolean validTargetName(String name)
    {
        if(name==null || name.length()==0 || name.length()>MAX_TARGET_NAME_LENGTH)return false;
        int first=name.codePointAt(0),last=name.codePointBefore(name.length());
        if(Character.isWhitespace(first) || Character.isSpaceChar(first) || Character.isWhitespace(last) || Character.isSpaceChar(last))return false;
        for(int i=0;i<name.length();)
        {
            char ch=name.charAt(i);
            if(Character.isHighSurrogate(ch)) {if(i+1>=name.length() || !Character.isLowSurrogate(name.charAt(i+1)))return false;}
            else if(Character.isLowSurrogate(ch))return false;
            int cp=name.codePointAt(i),type=Character.getType(cp);
            if(Character.isISOControl(cp) || cp==0xa7 || type==Character.FORMAT || type==Character.LINE_SEPARATOR || type==Character.PARAGRAPH_SEPARATOR)return false;
            i+=Character.charCount(cp);
        }
        return true;
    }
    public boolean toggleWhitelist(EntityPlayer player,Object container)
    {
        if(firing || enabled || player==null || container==null || player.openContainer!=container)return false;firing=true;
        try{if(!canManage(player) || enabled || player.openContainer!=container)return false;whitelist=!whitelist;markDirty();return true;}
        catch(RuntimeException failure){return false;}finally{firing=false;}
    }
    public boolean editTargetName(EntityPlayer player,String name,boolean add,Object container)
    {
        if(firing || enabled || player==null || container==null || player.openContainer!=container || !validTargetName(name))return false;firing=true;
        try
        {
            if(!canManage(player) || enabled || player.openContainer!=container)return false;
            int found=-1;for(int i=0;i<targetNames.size();i++)if(targetNames.get(i).equalsIgnoreCase(name)){found=i;break;}
            if(add){if(found>=0 || targetNames.size()>=MAX_TARGET_NAMES)return false;targetNames.add(name);targetIds.add(name.length()>1 && name.charAt(0)=='@');}
            else {if(found<0)return false;targetNames.remove(found);targetIds.remove(found);}
            markDirty();return true;
        }
        catch(RuntimeException failure){return false;}finally{firing=false;}
    }
    /** Target filters never grant permission to attack otherwise excluded entities. */
    private boolean nameAllowed(EntityLivingBase target)
    {
        try
        {
            String name=target.getCommandSenderName(),registryName=null;boolean found=false,registryRead=false;
            for(int i=0;i<targetNames.size();i++)
            {
                String entry=targetNames.get(i);
                if(targetIds.get(i))
                {
                    if(!registryRead){registryName=net.minecraft.entity.EntityList.getEntityString(target);registryRead=true;}
                    if(registryName!=null && entry.substring(1).equalsIgnoreCase(registryName)){found=true;break;}
                }
                else if(name!=null && entry.equalsIgnoreCase(name)){found=true;break;}
            }
            return whitelist ? found : !found;
        }
        catch(RuntimeException failure){return false;}
    }
    public boolean isEnabled(){return enabled;}
    public boolean isExport(){return export;}
    public boolean isShortRange(){return shortRange;}
    public boolean isRedstoneInverted(){return redstoneInverted;}
    public boolean toggleRedstoneInverted(EntityPlayer player) { return toggleRedstoneInverted(player,null); }
    public boolean toggleRedstoneInverted(EntityPlayer player,Object container)
    {
        if(firing || enabled)return false;firing=true;
        try{if(!canManage(player) || enabled || (container!=null && player.openContainer!=container))return false;redstoneInverted=!redstoneInverted;projectileEpoch++;markDirty();return true;}
        finally{firing=false;}
    }
    /** Upstream turret reads redstone at the master, but a linked pair must remain intact. */
    private boolean isPowered()
    {
        if(worldObj==null)return false;
        if(!hasTwoBlockMachineData())return worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord)!=redstoneInverted;
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        if(link==null || IEContent.blockGunTurretPrototype==null || IEContent.blockTwoBlockMachineDummy==null)return false;
        net.minecraft.tileentity.TileEntity part=TwoBlockMachineResolver.partner(worldObj,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this);
        if(!(part instanceof TileEntityTwoBlockMachineDummy))return false;
        boolean inverted=redstoneInverted;
        boolean signal=worldObj.isBlockIndirectlyGettingPowered(xCoord,yCoord,zCoord);
        return inverted==redstoneInverted && link.samePart(getTwoBlockMachineLink())
                && TwoBlockMachineResolver.partner(worldObj,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this)==part
                && signal!=inverted;
    }
    public boolean toggleRange(EntityPlayer player) { return toggleRange(player,null); }
    public boolean toggleRange(EntityPlayer player,Object container)
    {
        if(firing)return false;firing=true;
        try{if(!canManage(player) || (container!=null && player.openContainer!=container))return false;shortRange=!shortRange;projectileEpoch++;cancelCharge();markDirty();return true;}
        finally{firing=false;}
    }
    private int range()
    {
        int normal=Math.max(1,Math.min(16,Config.getInt("gun_turret_range_normal")));
        int shorter=Math.max(1,Math.min(normal,Config.getInt("gun_turret_range_short")));
        return shortRange?shorter:normal;
    }
    private int clientGuiRange=16;
    public int getGuiRange(){return worldObj!=null && worldObj.isRemote?clientGuiRange:range();}
    public void setClientGuiRange(int value){if(worldObj!=null && worldObj.isRemote)clientGuiRange=Math.max(1,Math.min(16,value));}
    public boolean isEmptyForRemoval(){return !firing && energy.getEnergyStored()==0 && inventory[0]==null && inventory[1]==null;}
    private boolean managementStateValid(net.minecraft.world.World world,EntityPlayer player,int x,int y,int z,
            ItemStack held,ItemStack snapshot,int slot,TwoBlockMachineLink link,net.minecraft.tileentity.TileEntity partner,boolean creative)
    {
        if(worldObj!=world || world.isRemote || player.worldObj!=world || player.isDead || player.capabilities.isCreativeMode!=creative
                || xCoord!=x || yCoord!=y || zCoord!=z || slot<0 || slot>=9 || player.inventory.currentItem!=slot
                || player.getHeldItem()!=held || !ItemStack.areItemStacksEqual(held,snapshot) || (held!=null && held.stackSize<=0)
                || !(player.getDistanceSq(x+.5,y+.5,z+.5)<=64) || !world.blockExists(x,y,z) || world.getTileEntity(x,y,z)!=this)return false;
        if(link==null)return !hasTwoBlockMachineData();
        TwoBlockMachineLayout.Position p=link.partnerPosition();
        return link.samePart(getTwoBlockMachineLink()) && player.getDistanceSq(p.x+.5,p.y+.5,p.z+.5)<=64
                && IEContent.blockGunTurretPrototype!=null && IEContent.blockTwoBlockMachineDummy!=null
                && TwoBlockMachineResolver.partner(world,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this)==partner;
    }
    private boolean canManage(EntityPlayer player)
    {
        if(worldObj==null || worldObj.isRemote || player==null || player.worldObj!=worldObj || player.isDead)return false;
        net.minecraft.world.World world=worldObj;int x=xCoord,y=yCoord,z=zCoord,slot=player.inventory.currentItem;
        ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();boolean creative=player.capabilities.isCreativeMode;
        try
        {
            TwoBlockMachineLink link=null;net.minecraft.tileentity.TileEntity partner=null;
            if(hasTwoBlockMachineData())
            {
                link=getTwoBlockMachineLink();
                if(link==null || IEContent.blockGunTurretPrototype==null || IEContent.blockTwoBlockMachineDummy==null)return false;
                partner=TwoBlockMachineResolver.partner(world,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this);
                if(!(partner instanceof TileEntityTwoBlockMachineDummy))return false;
            }
            if(!managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
            TwoBlockMachineLayout.Position p=link==null?null:link.partnerPosition();
            for(int i=0;i<(link==null?1:2);i++)
            {
                int px=i==0?x:p.x,py=i==0?y:p.y,pz=i==0?z:p.z;
                if(!player.canPlayerEdit(px,py,pz,1,held) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
                if(Protection.cantInteract(player,held,px,py,pz,1) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
                if(!player.canPlayerEdit(px,py,pz,1,held) || !managementStateValid(world,player,x,y,z,held,snapshot,slot,link,partner,creative))return false;
            }
            return true;
        }
        catch(RuntimeException failure){return false;}
    }
    public boolean toggleEnabled(EntityPlayer player) { return toggleEnabled(player,null); }
    public boolean toggleEnabled(EntityPlayer player,Object container)
    {
        if(firing)return false;firing=true;
        try{if(!canManage(player) || (container!=null && player.openContainer!=container))return false;enabled=!enabled;projectileEpoch++;cancelCharge();markDirty();return true;}
        finally{firing=false;}
    }
    public boolean toggleExport(EntityPlayer player) { return toggleExport(player,null); }
    public boolean toggleExport(EntityPlayer player,Object container)
    {
        if(firing)return false;firing=true;
        try{if(!canManage(player) || (container!=null && player.openContainer!=container))return false;export=!export;projectileEpoch++;cancelCharge();markDirty();return true;}
        finally{firing=false;}
    }
    /** Manual ammunition exchange. All debits precede writes to the other inventory. */
    public boolean exchangeAmmo(EntityPlayer player)
    {
        if(firing || player==null || worldObj==null || worldObj.isRemote)return false;
        firing=true;
        try
        {
            int slot=player.inventory.currentItem;
            if(slot<0 || slot>=9)return false;
            ItemStack held=player.getHeldItem();
            ItemStack heldSnapshot=held==null?null:held.copy();
            if(held!=null)
            {
                ItemStack old=inventory[0], snapshot=old==null?null:old.copy();
                if(!isItemValidForSlot(0,heldSnapshot) || heldSnapshot.stackSize>64
                        || (snapshot!=null && (!isItemValidForSlot(0,snapshot) || snapshot.stackSize>64
                        || !snapshot.isItemEqual(heldSnapshot) || !ItemStack.areItemStackTagsEqual(snapshot,heldSnapshot))))return false;
                int count=Math.min(heldSnapshot.stackSize,64-(snapshot==null?0:snapshot.stackSize));
                if(count<=0 || !canManage(player) || player.inventory.currentItem!=slot || player.getHeldItem()!=held
                        || !ItemStack.areItemStacksEqual(held,heldSnapshot) || !ItemStack.areItemStacksEqual(inventory[0],snapshot))return false;
                ItemStack remaining=heldSnapshot.copy();remaining.stackSize-=count;
                ItemStack replacement=remaining.stackSize==0?null:remaining;
                ItemStack expected=replacement==null?null:replacement.copy();
                player.inventory.setInventorySlotContents(slot,replacement);
                player.inventory.markDirty();
                // An untrusted callback can change access, the player or the target after debit.
                if(!canManage(player) || player.inventory.currentItem!=slot || player.getHeldItem()!=replacement || !ItemStack.areItemStacksEqual(player.getHeldItem(),expected)
                        || !ItemStack.areItemStacksEqual(inventory[0],snapshot))return false;
                ItemStack result=snapshot==null?heldSnapshot.copy():snapshot.copy();
                result.stackSize=(snapshot==null?0:snapshot.stackSize)+count;inventory[0]=result;markDirty();return true;
            }
            int index=inventory[1]!=null?1:(!enabled?0:-1);
            if(index<0)return false;
            ItemStack current=inventory[index],snapshot=current==null?null:current.copy();
            if(snapshot==null || snapshot.stackSize<=0 || snapshot.stackSize>Math.min(64,snapshot.getMaxStackSize())
                    || !canManage(player) || player.inventory.currentItem!=slot || player.getHeldItem()!=null
                    || !ItemStack.areItemStacksEqual(inventory[index],snapshot) || (index==0 && enabled))return false;
            inventory[index]=null;markDirty();
            if(!canManage(player) || player.inventory.currentItem!=slot || player.getHeldItem()!=null)return false;
            player.inventory.setInventorySlotContents(slot,snapshot);player.inventory.markDirty();return true;
        }
        catch(RuntimeException failure){return false;}
        finally{firing=false;}
    }
    /** Recover RF into a held RF item in output mode, with the same fail-safe policy as the mixer. */
    public boolean chargeHeldItem(final EntityPlayer player)
    {
        if(firing || player==null || !export || worldObj==null || worldObj.isRemote)return false;
        final int slot=player.inventory.currentItem;
        final ItemStack held=player.getHeldItem(),snapshot=held==null?null:held.copy();
        if(slot<0 || slot>=9)return false;
        int before=energy.getEnergyStored();firing=true;
        try
        {
            MixerChargeItem.Check check=new MixerChargeItem.Check(){public boolean valid(){return export && canManage(player)
                    && player.inventory.currentItem==slot && player.getHeldItem()==held && ItemStack.areItemStacksEqual(held,snapshot);}};
            if(!check.valid())return false;
            MixerChargeItem.Result result=MixerChargeItem.charge(energy,held,256,check);
            if(result==null || !check.valid())return false;
            player.inventory.setInventorySlotContents(slot,result.stack);player.inventory.markDirty();return true;
        }
        catch(RuntimeException failure){return false;}
        finally{try{if(energy.getEnergyStored()!=before)markDirty();}finally{firing=false;}}
    }
    private boolean chunksLoaded()
    {
        int r=range();
        if ((long)xCoord-r<Integer.MIN_VALUE || (long)xCoord+r>Integer.MAX_VALUE
                || (long)zCoord-r<Integer.MIN_VALUE || (long)zCoord+r>Integer.MAX_VALUE) return false;
        for(int x=(xCoord-r)>>4;x<=((xCoord+r)>>4);x++)
            for(int z=(zCoord-r)>>4;z<=((zCoord+r)>>4);z++) if(!worldObj.blockExists(x<<4,yCoord,z<<4))return false;
        return r==range();
    }
    private boolean ammoReady()
    {
        ItemStack ammo=inventory[0], casing=inventory[1];
        return ammo!=null && ammo.stackSize>0 && ammo.stackSize<=64 && isItemValidForSlot(0,ammo)
                && (casing==null || (casing.getItem()==IEContent.itemBullet && casing.getItemDamage()==((ammo.getItemDamage()==4 || ammo.getItemDamage()==6)?1:0)
                && casing.stackSize>0 && casing.stackSize<Math.min(64,casing.getMaxStackSize()) && !casing.hasTagCompound()));
    }
    private boolean ownerMayUseDummy(ItemStack held)
    {
        if(!hasTwoBlockMachineData())return true;
        TwoBlockMachineLink link=getTwoBlockMachineLink();
        if(link==null || worldObj==null)return false;
        net.minecraft.world.World world=worldObj;
        net.minecraft.tileentity.TileEntity part=TwoBlockMachineResolver.partner(world,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this);
        if(!(part instanceof TileEntityTwoBlockMachineDummy))return false;
        TwoBlockMachineLayout.Position p=link.partnerPosition();
        return owner.canInteract(held,p.x,p.y,p.z,1) && worldObj==world && link.samePart(getTwoBlockMachineLink())
                && TwoBlockMachineResolver.partner(world,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this)==part;
    }
    private boolean validTarget(EntityLivingBase target)
    {
        if(worldObj==null || worldObj.isRemote || !enabled || export || !owner.hasOwner() || target==null
                || !targetCategoryAllowed(target) || target.isDead || target.getHealth()<=0 || target.worldObj!=worldObj || worldObj.getEntityByID(target.getEntityId())!=target || !nameAllowed(target)
                || !worldObj.blockExists(xCoord,yCoord,zCoord) || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this
                || !isPowered()) return false;
        net.minecraft.world.World shotWorld=worldObj;
        double ox=xCoord+.5,oy=yCoord+.5,oz=zCoord+.5;
        double tx=target.posX,ty=target.posY+target.height*.5,tz=target.posZ;
        int checkedRange=range();
        if(!TurretTargetRules.inRange(ox,oy,oz,tx,ty,tz,checkedRange))return false;
        int x=MathHelper.floor_double(tx),y=MathHelper.floor_double(ty),z=MathHelper.floor_double(tz);
        if(!targetSnapshotValid(shotWorld,target,ox,oy,oz,tx,ty,tz,x,y,z,checkedRange))return false;
        if(!owner.canInteract(null,xCoord,yCoord,zCoord,1)
                || !targetSnapshotValid(shotWorld,target,ox,oy,oz,tx,ty,tz,x,y,z,checkedRange))return false;
        if(!ownerMayUseDummy(null) || !targetSnapshotValid(shotWorld,target,ox,oy,oz,tx,ty,tz,x,y,z,checkedRange))return false;
        if(!owner.canInteract(null,x,y,z,1)
                || !targetSnapshotValid(shotWorld,target,ox,oy,oz,tx,ty,tz,x,y,z,checkedRange))return false;
        if(!owner.canDamage(target)
                || !targetSnapshotValid(shotWorld,target,ox,oy,oz,tx,ty,tz,x,y,z,checkedRange))return false;
        // Protection hooks are external code: reject stale positions or a replaced tile.
        if(worldObj!=shotWorld || xCoord+.5!=ox || yCoord+.5!=oy || zCoord+.5!=oz || !owner.hasOwner()
                || target.isDead || target.worldObj!=worldObj || target.posX!=tx || target.posY+target.height*.5!=ty
                || target.posZ!=tz || !enabled || export || !worldObj.blockExists(xCoord,yCoord,zCoord)
                || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this || !worldObj.blockExists(x,y,z)
                || !isPowered())return false;
        // Exit both cells for a linked turret, checking bystanders in the skipped segment.
        double dx=tx-ox,dy=ty-oy,dz=tz-oz;
        boolean paired=hasTwoBlockMachineData();
        double t=TurretVisualAim.projectileExit(dx,dy,dz,paired);
        if(Double.isNaN(t) || Double.isInfinite(t) || t<=0 || t>=1)return false;
        Vec3 start=Vec3.createVectorHelper(ox+dx*t,oy+dy*t,oz+dz*t),end=Vec3.createVectorHelper(tx,ty,tz);
        if(paired && !clearEntities(target,Vec3.createVectorHelper(ox,oy,oz),start))return false;
        if(worldObj.rayTraceBlocks(start,end)!=null || !clearEntities(target,start,end))return false;
        // The visibility scan invokes foreign entity methods; reject changed target or tile afterwards.
        return range()==checkedRange && worldObj==shotWorld && xCoord+.5==ox && yCoord+.5==oy && zCoord+.5==oz && owner.hasOwner()
                && target.worldObj==worldObj && !target.isDead && target.posX==tx && target.posY+target.height*.5==ty
                && target.posZ==tz && enabled && !export && worldObj.blockExists(xCoord,yCoord,zCoord)
                && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this && isPowered() && nameAllowed(target)
                && target.worldObj==worldObj && !target.isDead && target.getHealth()>0 && worldObj.getEntityByID(target.getEntityId())==target
                && target.posX==tx && target.posY+target.height*.5==ty && target.posZ==tz
                && worldObj.blockExists(xCoord,yCoord,zCoord) && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this && enabled && !export && isPowered()
                && targetCategoryAllowed(target) && worldObj==shotWorld && xCoord+.5==ox && yCoord+.5==oy && zCoord+.5==oz
                && target.worldObj==worldObj && !target.isDead && target.getHealth()>0 && worldObj.getEntityByID(target.getEntityId())==target
                && target.posX==tx && target.posY+target.height*.5==ty && target.posZ==tz && enabled && !export && owner.hasOwner() && worldObj.blockExists(xCoord,yCoord,zCoord)
                && worldObj.getTileEntity(xCoord,yCoord,zCoord)==this && isPowered() && range()==checkedRange;
    }
    private boolean targetSnapshotValid(net.minecraft.world.World world,EntityLivingBase target,
            double ox,double oy,double oz,double tx,double ty,double tz,int x,int y,int z,int checkedRange)
    {
        return worldObj==world && !world.isRemote && xCoord+.5==ox && yCoord+.5==oy && zCoord+.5==oz
                && owner.hasOwner() && enabled && !export && range()==checkedRange
                && world.blockExists(xCoord,yCoord,zCoord) && world.getTileEntity(xCoord,yCoord,zCoord)==this
                && world.blockExists(x,y,z) && target.worldObj==world && !target.isDead
                && target.posX==tx && target.posY+target.height*.5==ty && target.posZ==tz && isPowered();
    }
    private static boolean isTamed(EntityLivingBase target)
    {return target instanceof net.minecraft.entity.passive.EntityTameable && ((net.minecraft.entity.passive.EntityTameable)target).isTamed();}
    /** Other collidable entities block a shot, but are never themselves damaged by this check. */
    private boolean clearEntities(EntityLivingBase target,Vec3 start,Vec3 end)
    {
        AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(Math.min(start.xCoord,end.xCoord),Math.min(start.yCoord,end.yCoord),Math.min(start.zCoord,end.zCoord),
                Math.max(start.xCoord,end.xCoord),Math.max(start.yCoord,end.yCoord),Math.max(start.zCoord,end.zCoord)).expand(.01,.01,.01);
        List<?> candidates=worldObj.getEntitiesWithinAABBExcludingEntity(null,bounds);
        if(candidates==null || candidates.size()>256)return false;
        for(Object object:candidates)
        {
            if(!(object instanceof Entity))return false;
            Entity entity=(Entity)object;
            if(entity==target || entity.isDead || !entity.canBeCollidedWith())continue;
            if(entity.boundingBox==null || entity.boundingBox.isVecInside(start) || entity.boundingBox.calculateIntercept(start,end)!=null)return false;
        }
        return true;
    }
    /** Homing may only follow the original target while all live protection checks still pass. */
    public boolean mayGuideProjectile(EntityTurretShot shot,EntityLivingBase target,int ammunition)
    {
        if(firing || shot==null || target==null || (ammunition!=7 && ammunition!=8) || !shot.isFollowing(this,target,ammunition))return false;
        firing=true;
        try{return chunksLoaded() && validTarget(target) && shot.isFollowing(this,target,ammunition);}
        catch(RuntimeException failure){return false;}
        finally{firing=false;}
    }
    /** A shot may only damage its bound target after rechecking the live owner and world. */
    public boolean impactProjectile(EntityTurretShot shot,EntityLivingBase target,int ammunition,double tx,double ty,double tz)
    {
        if(firing || shot==null || target==null || (ammunition!=2 && ammunition!=3 && ammunition!=4 && ammunition!=6 && ammunition!=7 && ammunition!=8 && ammunition!=9) || !shot.isBoundTo(this,target,ammunition))return false;
        firing=true;
        try
        {
            if(!chunksLoaded() || !validTarget(target) || !shot.isBoundTo(this,target,ammunition)
                    || target.posX!=tx || target.posY!=ty || target.posZ!=tz)return false;
            DamageSource damage;
            if(ammunition==9)
            {
                com.emoniph.witchery.util.EntityDamageSourceIndirectSilver silver=new com.emoniph.witchery.util.EntityDamageSourceIndirectSilver(shot,null);
                silver.setProjectile();silver.damageType="ieRevolver_silver";damage=silver;
            }
            else {damage=new GunDamage();if(ammunition==3)damage.setDamageBypassesArmor();}
            float amount=projectileDamage(ammunition,shot.isWolfpackFragment());
            if(amount<=0)return false;
            boolean fragment=shot.isWolfpackFragment();
            int previousImmunity=target.hurtResistantTime;
            boolean hit=false;
            if(fragment)target.hurtResistantTime=0;
            try{hit=target.attackEntityFrom(damage,amount);}
            finally{if(fragment && !hit && target.hurtResistantTime==0)target.hurtResistantTime=previousImmunity;}
            if(hit && (ammunition==4 || ammunition==6))target.hurtResistantTime=0;
            // Damage callbacks can revoke access, move the target or replace the turret.
            // Fire is a separate effect and must be authorized again after the hit.
            if(hit && ammunition==6 && target.posX==tx && target.posY==ty && target.posZ==tz
                    && chunksLoaded() && shot.isBoundTo(this,target,ammunition) && validTarget(target)
                    && target.posX==tx && target.posY==ty && target.posZ==tz
                    && shot.isBoundTo(this,target,ammunition) && chunksLoaded()) target.setFire(3);
            return hit;
        }
        catch(RuntimeException failure){return false;}
        finally{firing=false;}
    }
    private boolean pairAvailable()
    {
        if(!hasTwoBlockMachineData())return true;
        return getTwoBlockMachineLink()!=null && IEContent.blockGunTurretPrototype!=null && IEContent.blockTwoBlockMachineDummy!=null
                && TwoBlockMachineResolver.partner(worldObj,IEContent.blockGunTurretPrototype,IEContent.blockTwoBlockMachineDummy,this) instanceof TileEntityTwoBlockMachineDummy;
    }
    /** Bounded casing export to the inventory below, never a world item drop. */
    private void pushCasings()
    {
        if(firing || !autoOutput || !owner.hasOwner() || inventory[1]==null || yCoord<=0 || worldObj==null || worldObj.isRemote || !pairAvailable())return;
        final net.minecraft.world.World world=worldObj;final int x=xCoord,y=yCoord,z=zCoord;
        if(!world.blockExists(x,y-1,z))return;
        final net.minecraft.tileentity.TileEntity target=world.getTileEntity(x,y-1,z);
        if(!(target instanceof IInventory) || target==this)return;
        firing=true;
        try
        {
            AutoWorkbenchItemOutput.transfer(new AutoWorkbenchItemOutput.Source(){
                public ItemStack peek(){return inventory[1];}
                public boolean allowed(ItemStack stack)
                {
                    return autoOutput && owner.hasOwner() && pairAvailable() && worldObj==world && xCoord==x && yCoord==y && zCoord==z
                            && world.blockExists(x,y,z) && world.getTileEntity(x,y,z)==TileEntityGunTurretPrototype.this
                            && world.blockExists(x,y-1,z) && world.getTileEntity(x,y-1,z)==target
                            && owner.canInteract(stack.copy(),x,y,z,0)
                            && autoOutput && owner.hasOwner() && pairAvailable() && worldObj==world && xCoord==x && yCoord==y && zCoord==z
                            && world.blockExists(x,y,z) && world.getTileEntity(x,y,z)==TileEntityGunTurretPrototype.this
                            && world.blockExists(x,y-1,z) && world.getTileEntity(x,y-1,z)==target
                            && ownerMayUseDummy(stack.copy()) && pairAvailable() && worldObj==world
                            && world.blockExists(x,y-1,z) && world.getTileEntity(x,y-1,z)==target
                            && owner.canInteract(stack.copy(),x,y-1,z,1)
                            && worldObj==world && xCoord==x && yCoord==y && zCoord==z
                            && world.blockExists(x,y,z) && world.getTileEntity(x,y,z)==TileEntityGunTurretPrototype.this
                            && world.blockExists(x,y-1,z) && world.getTileEntity(x,y-1,z)==target && autoOutput && owner.hasOwner() && pairAvailable();
                }
                public boolean reserve(ItemStack expected,int count)
                {
                    if(!allowed(expected))return false;
                    ItemStack actual=inventory[1];
                    if(actual==null || count<=0 || count>actual.stackSize || !ItemStack.areItemStacksEqual(actual,expected))return false;
                    actual.stackSize-=count;if(actual.stackSize==0)inventory[1]=null;markDirty();return true;
                }
            },(IInventory)target,1,16);
        }
        catch(RuntimeException failure){/* A foreign inventory may have accepted items before throwing; never refund. */}
        finally{firing=false;}
    }
    @Override public void updateEntity()
    {
        if(worldObj==null)return;
        if(worldObj.isRemote){updateClientAim();if(clientTraceTicks>0)clientTraceTicks--;if(clientRecoilTicks>0)clientRecoilTicks--;return;}
        if(firing)return;
        if(traceLifetime>0)traceLifetime--;
        if(shotLifetime>0)shotLifetime--;
        if(autoOutput && worldObj.getTotalWorldTime()%20==((xCoord^zCoord)&15))pushCasings();
        if(cooldownTicks>0)cooldownTicks--;
        firing=true;
        try
        {
            if(!enabled || export || !owner.hasOwner() || !worldObj.blockExists(xCoord,yCoord,zCoord)
                    || worldObj.getTileEntity(xCoord,yCoord,zCoord)!=this || !isPowered())
            {cancelCharge();return;}
            int idle=idleCost();
            if(energy.getEnergyStored()<idle){cancelCharge();return;}
            if(idle>0){energy.extractEnergy(idle,false);markDirty();}
            int cost=shotCost();
            if(energy.getEnergyStored()<cost || !ammoReady() || !chunksLoaded())
            {cancelCharge();return;}
            if(chargingTarget!=null && (chargingCost!=cost || chargingRange!=range())){cancelCharge();return;}
            if(cooldownTicks>0){cancelCharge();return;}
            if(chargingTarget==null)
            {
                if(worldObj.getTotalWorldTime()%20!=((xCoord^zCoord)&15))return;
                int r=range();AxisAlignedBB box=AxisAlignedBB.getBoundingBox(xCoord+.5-r,yCoord+.5-r,zCoord+.5-r,
                        xCoord+.5+r,yCoord+.5+r,zCoord+.5+r);
                List<?> candidates=worldObj.getEntitiesWithinAABB(EntityLivingBase.class,box);
                if(candidates==null)return;
                EntityLivingBase best=null;double bestDistance=Double.POSITIVE_INFINITY;
                int count=candidates.size(), scanned=Math.min(count,64);
                int start=count==0 ? 0 : scanCursor%count;
                // Rotate the bounded window so a stable list cannot starve later entities forever.
                scanCursor=count==0 ? 0 : (int)(((long)start+scanned)%count);
                for(int i=0;i<scanned;i++)
                {
                    Object candidate=candidates.get((int)(((long)start+i)%count));
                    if(!(candidate instanceof EntityLivingBase))continue;
                    EntityLivingBase living=(EntityLivingBase)candidate;
                    if(!validTarget(living))continue;
                    double dx=living.posX-(xCoord+.5),dy=living.posY+living.height*.5-(yCoord+.5),dz=living.posZ-(zCoord+.5);
                    double distance=dx*dx+dy*dy+dz*dz;
                    if(distance<bestDistance){best=living;bestDistance=distance;}
                }
                if(best==null)return;
                if(r!=range() || shotCost()!=cost)return;
                chargingTarget=best;chargingCost=cost;chargingRange=r;chargeTicks=0;chargingAmmo=inventory[0].copy();chargingCasings=inventory[1]==null?null:inventory[1].copy();
            }
            EntityLivingBase target=chargingTarget;
            if(!chunksLoaded() || !validTarget(target) || !ammoReady() || !chargeInventoryUnchanged() || energy.getEnergyStored()<cost || shotCost()!=cost || chargingRange!=range())
            {cancelCharge();return;}
            updateAim(target);
            if(++chargeTicks<CHARGE_TICKS)return;
            if(!chunksLoaded() || !validTarget(target) || !ammoReady() || !chargeInventoryUnchanged() || energy.getEnergyStored()<cost || shotCost()!=cost || chargingRange!=range())
            {cancelCharge();return;}
            int ammunition=inventory[0].getItemDamage();
            if(energy.extractEnergy(cost,false)!=cost){markDirty();cancelCharge();return;}
            if(--inventory[0].stackSize==0)inventory[0]=null;
            if(inventory[1]==null)inventory[1]=new ItemStack(IEContent.itemBullet,1,(ammunition==4 || ammunition==6)?1:0);else inventory[1].stackSize++;
            markDirty();cooldownTicks=COOLDOWN_TICKS;
            if(chunksLoaded() && validTarget(target) && chargingRange==range())
            {
                net.minecraft.world.World shotWorld=worldObj;int x=xCoord,y=yCoord,z=zCoord;
                boolean spawned=false;
                int pellets=ammunition==4?10:ammunition==6?30:1;
                for(int i=0;i<pellets;i++)
                {
                    if(worldObj!=shotWorld || xCoord!=x || yCoord!=y || zCoord!=z || !chunksLoaded() || !validTarget(target)
                            || !shotWorld.blockExists(x,y,z) || shotWorld.getTileEntity(x,y,z)!=this || chargingRange!=range())break;
                    double sx=0,sy=0,sz=0;
                    if(pellets>1 && (ammunition!=6 || i>0))
                    {
                        sx=Math.max(-.3,Math.min(.3,shotWorld.rand.nextGaussian()*.1));
                        sy=Math.max(-.3,Math.min(.3,shotWorld.rand.nextGaussian()*.1));
                        sz=Math.max(-.3,Math.min(.3,shotWorld.rand.nextGaussian()*.1));
                    }
                    EntityTurretShot shot=new EntityTurretShot(shotWorld,this,target,ammunition,sx,sy,sz);
                    if(hasTwoBlockMachineData())
                    {
                        // Each spread pellet exits along a different ray; do not skip a
                        // bystander occupying either machine cell on that ray.
                        Vec3 origin=Vec3.createVectorHelper(x+.5,y+.5,z+.5);
                        Vec3 departure=Vec3.createVectorHelper(shot.posX,shot.posY,shot.posZ);
                        if(!shot.isFollowing(this,target,ammunition) || !clearEntities(target,origin,departure)
                                || !validTarget(target) || !shot.isFollowing(this,target,ammunition)
                                || worldObj!=shotWorld || xCoord!=x || yCoord!=y || zCoord!=z || chargingRange!=range())break;
                    }
                    if(shotWorld.spawnEntityInWorld(shot))spawned=true;
                }
                if(spawned && worldObj==shotWorld && !shotWorld.isRemote && shotWorld.blockExists(x,y,z)
                        && shotWorld.getTileEntity(x,y,z)==this && xCoord==x && yCoord==y && zCoord==z)
                {
                    if(++shotSequence==0)shotSequence=1;
                    shotLifetime=5;shotWorld.markBlockForUpdate(x,y,z);
                    if(worldObj==shotWorld && shotWorld.blockExists(x,y,z) && shotWorld.getTileEntity(x,y,z)==this)
                        shotWorld.playSoundEffect(x+.5,y+.5,z+.5,"immersiveengineering:revolverFire",1f,1f);
                }
            }
            cancelCharge();
        }
        catch(RuntimeException failure){cancelCharge();}
        finally{firing=false;}
    }
    @Override public void readFromNBT(NBTTagCompound nbt)
    {
        if(firing) throw new IllegalStateException("Gun turret is busy");
        super.readFromNBT(nbt);
    }
    @Override public void readCustomNBT(NBTTagCompound nbt,boolean desc)
    {
        if(firing) throw new IllegalStateException("Gun turret is busy");
        linkStorage.read(nbt);
        energy.readFromNBT(nbt);energy.setEnergyStored(energy.getEnergyStored());
        if(!desc){projectileEpoch++;owner.readFromNBT(nbt.getCompoundTag("gunTurretOwner"));inventory=Utils.readInventory(nbt.getTagList("inventory",10),2);shortRange=nbt.getBoolean("gunShortRange");redstoneInverted=nbt.getBoolean("gunRedstoneInverted");whitelist=nbt.getBoolean("gunWhitelist");autoOutput=nbt.getBoolean("gunAutoOutput");attackAnimals=nbt.getBoolean("gunAttackAnimals");attackNeutrals=nbt.getBoolean("gunAttackNeutrals");targetNames.clear();targetIds.clear();
            int count=Math.max(0,Math.min(MAX_TARGET_NAMES,nbt.getInteger("gunTargetCount")));
            for(int i=0;i<count;i++){String name=nbt.getString("gunTarget"+i);boolean duplicate=false;for(String existing:targetNames)if(existing.equalsIgnoreCase(name))duplicate=true;if(!duplicate && validTargetName(name)){targetNames.add(name);targetIds.add(name.length()>1 && name.charAt(0)=='@' && nbt.getBoolean("gunTargetId"+i));}}
            enabled=false;export=false;scanCursor=0;traceLifetime=0;clientTraceTicks=0;clientTraceSequence=0;shotLifetime=0;clientRecoilTicks=0;clientShotSequence=0;chargingTarget=null;chargingAmmo=null;chargingCasings=null;chargeTicks=0;chargingCost=0;chargingRange=0;cooldownTicks=0;aimActive=false;clientAimActive=false;visualYaw=previousVisualYaw=visualPitch=previousVisualPitch=0;}
        else if(worldObj!=null && worldObj.isRemote)
        {
            int shot=nbt.getInteger("gunShotSequence"),ticks=nbt.getInteger("gunShotTicks");
            if(nbt.hasKey("gunShotSequence",3) && nbt.hasKey("gunShotTicks",3)
                    && shot!=0 && (clientShotSequence==0 || shot-clientShotSequence>0) && ticks>0 && ticks<=5)
            {clientShotSequence=shot;clientRecoilTicks=ticks;}
            int ax=nbt.getInteger("gunAimX"),ay=nbt.getInteger("gunAimY"),az=nbt.getInteger("gunAimZ");
            clientAimActive=nbt.getBoolean("gunAimActive") && ax>=-4096 && ax<=4096 && ay>=-4096 && ay<=4096 && az>=-4096 && az<=4096;
            if(clientAimActive){clientAimX=ax;clientAimY=ay;clientAimZ=az;}
            int sequence=nbt.getInteger("gunTraceSequence"),x=nbt.getInteger("gunTraceX"),y=nbt.getInteger("gunTraceY"),z=nbt.getInteger("gunTraceZ");
            if(sequence!=0 && sequence!=clientTraceSequence && x>=-4096 && x<=4096 && y>=-4096 && y<=4096 && z>=-4096 && z<=4096)
            {clientTraceSequence=sequence;clientTraceX=x;clientTraceY=y;clientTraceZ=z;clientTraceTicks=5;}
        }
    }
    @Override public void writeCustomNBT(NBTTagCompound nbt,boolean desc)
    {
        linkStorage.write(nbt);
        energy.writeToNBT(nbt);
        if(!desc){NBTTagCompound tag=new NBTTagCompound();owner.writeToNBT(tag);nbt.setTag("gunTurretOwner",tag);nbt.setTag("inventory",Utils.writeInventory(inventory));nbt.setBoolean("gunShortRange",shortRange);nbt.setBoolean("gunRedstoneInverted",redstoneInverted);nbt.setBoolean("gunWhitelist",whitelist);nbt.setBoolean("gunAutoOutput",autoOutput);nbt.setBoolean("gunAttackAnimals",attackAnimals);nbt.setBoolean("gunAttackNeutrals",attackNeutrals);nbt.setInteger("gunTargetCount",targetNames.size());for(int i=0;i<targetNames.size();i++){nbt.setString("gunTarget"+i,targetNames.get(i));nbt.setBoolean("gunTargetId"+i,targetIds.get(i));}}
        else {
            nbt.setBoolean("gunAimActive",aimActive);
            if(shotLifetime>0){nbt.setInteger("gunShotSequence",shotSequence);nbt.setInteger("gunShotTicks",shotLifetime);}
            if(aimActive){nbt.setInteger("gunAimX",aimX);nbt.setInteger("gunAimY",aimY);nbt.setInteger("gunAimZ",aimZ);}
            if(traceLifetime>0){nbt.setInteger("gunTraceSequence",traceSequence);nbt.setInteger("gunTraceX",traceX);nbt.setInteger("gunTraceY",traceY);nbt.setInteger("gunTraceZ",traceZ);}
        }
    }
    @Override public int getSizeInventory(){return 2;}
    @Override public ItemStack getStackInSlot(int i)
    {
        ItemStack stack=i>=0 && i<2?inventory[i]:null;
        if(stack==null || !firing)return stack;
        try{return stack.copy();}catch(RuntimeException failure){return null;}
    }
    @Override public ItemStack decrStackSize(int i,int n)
    {
        ItemStack stack=getStackInSlot(i);if(firing || stack==null || n<=0)return null;
        ItemStack result;if(stack.stackSize<=n){result=stack;inventory[i]=null;}else result=stack.splitStack(n);
        markDirty();return result;
    }
    @Override public ItemStack getStackInSlotOnClosing(int i){return decrStackSize(i,Integer.MAX_VALUE);}
    @Override public void setInventorySlotContents(int i,ItemStack stack)
    {
        if(firing || i<0 || i>=2)return;
        inventory[i]=stack;if(stack!=null && stack.stackSize>64)stack.stackSize=64;markDirty();
    }
    @Override public String getInventoryName(){return "container.ImmersiveEngineering.gunTurretPrototype";}
    @Override public boolean hasCustomInventoryName(){return false;}
    @Override public int getInventoryStackLimit(){return 64;}
    @Override public boolean isUseableByPlayer(EntityPlayer player){return canAccessGui(player);}
    @Override public void openInventory(){}
    @Override public void closeInventory(){}
    /** One shared policy for manual loading, GUI and automation. */
    public static boolean isSupportedAmmo(ItemStack stack){return stack!=null && stack.stackSize>0 && stack.getItem()!=null && stack.getItem()==IEContent.itemBullet && (stack.getItemDamage()==2 || stack.getItemDamage()==3 || stack.getItemDamage()==4 || stack.getItemDamage()==6 || stack.getItemDamage()==7 || stack.getItemDamage()==8 || stack.getItemDamage()==9) && !stack.hasTagCompound();}
    @Override public boolean isItemValidForSlot(int slot,ItemStack stack){return slot==0 && isSupportedAmmo(stack);}
    @Override public int[] getAccessibleSlotsFromSide(int side){return firing || side<0 || side>5?NONE.clone():side==0?OUTPUT.clone():INPUT.clone();}
    @Override public boolean canInsertItem(int slot,ItemStack stack,int side){return !firing && side>0 && side<6 && isItemValidForSlot(slot,stack);}
    @Override public boolean canExtractItem(int slot,ItemStack stack,int side){return !firing && side==0 && (slot==1 || (slot==0 && !enabled));}
    @Override public boolean canConnectEnergy(ForgeDirection side){return side!=null && side!=ForgeDirection.UNKNOWN;}
    @Override public int receiveEnergy(ForgeDirection side,int amount,boolean simulate)
    {
        if(worldObj==null || worldObj.isRemote || firing || export || !canConnectEnergy(side) || amount<=0)return 0;
        int n=energy.receiveEnergy(amount,simulate);if(!simulate && n>0)markDirty();return n;
    }
    @Override public int extractEnergy(ForgeDirection side,int amount,boolean simulate)
    {
        if(worldObj==null || worldObj.isRemote || firing || !export || !canConnectEnergy(side) || amount<=0)return 0;
        int n=energy.extractEnergy(Math.min(256,amount),simulate);if(!simulate && n>0)markDirty();return n;
    }
    @Override public int getEnergyStored(ForgeDirection side){return energy.getEnergyStored();}
    @Override public int getMaxEnergyStored(ForgeDirection side){return energy.getMaxEnergyStored();}
}
