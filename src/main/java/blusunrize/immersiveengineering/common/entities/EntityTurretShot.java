package blusunrize.immersiveengineering.common.entities;

import java.util.List;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.blocks.turret.TurretVisualAim;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Short-lived, non-persistent projectile bound to the live prototype and its selected target. */
public final class EntityTurretShot extends Entity
{
    private TileEntityGunTurretPrototype source;
    private EntityLivingBase target;
    private int ammunition,age,sourceX,sourceY,sourceZ;
    private long sourceEpoch;
    private boolean processing,impacting,wolfpackFragment;
    public boolean isWolfpackFragment(){return ammunition==8 && wolfpackFragment;}
    public EntityTurretShot(World world){super(world);setSize(.125f,.125f);}
    public EntityTurretShot(World world,TileEntityGunTurretPrototype source,EntityLivingBase target,int ammunition)
    {this(world,source,target,ammunition,0,0,0);}
    public EntityTurretShot(World world,TileEntityGunTurretPrototype source,EntityLivingBase target,int ammunition,double spreadX,double spreadY,double spreadZ)
    {
        this(world);this.source=source;this.target=target;this.ammunition=ammunition;sourceEpoch=source.getProjectileEpoch();sourceX=source.xCoord;sourceY=source.yCoord;sourceZ=source.zCoord;
        double ox=source.xCoord+.5,oy=source.yCoord+.5,oz=source.zCoord+.5;
        double dx=target.posX-ox,dy=target.posY+target.height*.5-oy,dz=target.posZ-oz;
        double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(!finite(length) || length<=.501 || !finite(spreadX) || !finite(spreadY) || !finite(spreadZ))return;
        dx=dx/length+spreadX;dy=dy/length+spreadY;dz=dz/length+spreadZ;
        double max=Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz)));length=Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(max<=0 || !finite(length) || length<=0)return;
        double step=TurretVisualAim.projectileExit(dx,dy,dz,source.hasTwoBlockMachineData());
        if(!finite(step) || step<=0)return;
        setPosition(ox+dx*step,oy+dy*step,oz+dz*step);
        motionX=dx/length;motionY=dy/length;motionZ=dz/length;
        rotationYaw=(float)(Math.atan2(motionX,motionZ)*180/Math.PI);
        rotationPitch=(float)(Math.atan2(motionY,Math.sqrt(motionX*motionX+motionZ*motionZ))*180/Math.PI);
    }
    private EntityTurretShot(World world,TileEntityGunTurretPrototype source,EntityLivingBase target,Vec3 point,double dx,double dy,double dz)
    {
        this(world);this.source=source;this.target=target;this.ammunition=8;this.wolfpackFragment=true;
        sourceEpoch=source.getProjectileEpoch();sourceX=source.xCoord;sourceY=source.yCoord;sourceZ=source.zCoord;
        setPosition(point.xCoord,point.yCoord,point.zCoord);motionX=dx;motionY=dy;motionZ=dz;
    }
    private static boolean finite(double v){return !Double.isNaN(v) && !Double.isInfinite(v);}
    @Override protected void entityInit(){}
    @Override protected void readEntityFromNBT(NBTTagCompound nbt){source=null;target=null;}
    @Override protected void writeEntityToNBT(NBTTagCompound nbt){}
    @Override public boolean canBeCollidedWith(){return false;}
    public boolean isFollowing(TileEntityGunTurretPrototype source,EntityLivingBase target,int ammunition)
    {return !isDead && this.ammunition==ammunition && this.source==source && this.target==target && worldObj!=null
            && source.getWorldObj()==worldObj && source.isProjectileCurrent(sourceEpoch) && source.xCoord==sourceX && source.yCoord==sourceY && source.zCoord==sourceZ;}
    public boolean isBoundTo(TileEntityGunTurretPrototype source,EntityLivingBase target,int ammunition)
    {return impacting && isFollowing(source,target,ammunition);}
    /** Check all columns touched by a one-block step without causing chunk loads. */
    private boolean loaded(Vec3 a,Vec3 b)
    {
        int x0=MathHelper.floor_double(Math.min(a.xCoord,b.xCoord)-.0625),x1=MathHelper.floor_double(Math.max(a.xCoord,b.xCoord)+.0625);
        int y0=MathHelper.floor_double(Math.min(a.yCoord,b.yCoord)-.0625),y1=MathHelper.floor_double(Math.max(a.yCoord,b.yCoord)+.0625);
        int z0=MathHelper.floor_double(Math.min(a.zCoord,b.zCoord)-.0625),z1=MathHelper.floor_double(Math.max(a.zCoord,b.zCoord)+.0625);
        if(y0<0 || y1>=worldObj.getActualHeight() || (long)x1-x0>2 || (long)y1-y0>2 || (long)z1-z0>2)return false;
        for(int x=x0;;x++){for(int y=y0;;y++){for(int z=z0;;z++){if(!worldObj.blockExists(x,y,z))return false;if(z==z1)break;}if(y==y1)break;}if(x==x1)break;}
        return true;
    }
    @Override public void onUpdate()
    {
        if(processing || isDead)return;
        processing=true;
        try
        {
            super.onUpdate();
            if(worldObj==null || isDead)return;
            if(worldObj.isRemote)
            {
                if(++age>30 || !finite(posX) || !finite(posY) || !finite(posZ) || !finite(motionX) || !finite(motionY) || !finite(motionZ))
                {setDead();return;}
                if(motionX!=0 || motionY!=0 || motionZ!=0)
                {
                    rotationYaw=(float)(Math.atan2(motionX,motionZ)*180/Math.PI);
                    rotationPitch=(float)(Math.atan2(motionY,Math.sqrt(motionX*motionX+motionZ*motionZ))*180/Math.PI);
                    prevRotationYaw=rotationYaw;prevRotationPitch=rotationPitch;
                }
                setPosition(posX+motionX,posY+motionY,posZ+motionZ);return;
            }
            updateServer();
        }
        catch(RuntimeException failure){setDead();}
        finally{processing=false;}
    }
    private void updateServer()
    {
        if(++age>(ammunition==6?9:24) || source==null || target==null || target.isDead || target.worldObj!=worldObj
                || worldObj.getEntityByID(target.getEntityId())!=target || source.getWorldObj()!=worldObj
                || source.xCoord!=sourceX || source.yCoord!=sourceY || source.zCoord!=sourceZ
                || !worldObj.blockExists(source.xCoord,source.yCoord,source.zCoord)
                || worldObj.getTileEntity(source.xCoord,source.yCoord,source.zCoord)!=source || !source.isProjectileCurrent(sourceEpoch)
                || !finite(posX) || !finite(posY) || !finite(posZ) || !finite(motionX) || !finite(motionY) || !finite(motionZ)
                || Math.abs(motionX)>1 || Math.abs(motionY)>1 || Math.abs(motionZ)>1
                || motionX*motionX+motionY*motionY+motionZ*motionZ<.99
                || motionX*motionX+motionY*motionY+motionZ*motionZ>1.01)
        {setDead();return;}
        if((ammunition==7 && age>5) || (isWolfpackFragment() && age>2))
        {
            if(!source.mayGuideProjectile(this,target,ammunition)){setDead();return;}
            double dx=target.posX-posX,dy=target.posY+target.height*.5-posY,dz=target.posZ-posZ;
            double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
            if(!finite(length)){setDead();return;}
            if(length>.0001)
            {
                double turn=isWolfpackFragment()?.65:.25;
                dx=(1-turn)*motionX+turn*dx/length;dy=(1-turn)*motionY+turn*dy/length;dz=(1-turn)*motionZ+turn*dz/length;
                length=Math.sqrt(dx*dx+dy*dy+dz*dz);
                if(!finite(length) || length<.0001){setDead();return;}
                motionX=dx/length;motionY=dy/length;motionZ=dz/length;
            }
        }
        Vec3 start=Vec3.createVectorHelper(posX,posY,posZ),end=Vec3.createVectorHelper(posX+motionX,posY+motionY,posZ+motionZ);
        if(!loaded(start,end)){setDead();return;}
        MovingObjectPosition block=worldObj.rayTraceBlocks(start,end);
        if(block!=null && block.hitVec==null){setDead();return;}
        double closest=block==null?Double.POSITIVE_INFINITY:start.distanceTo(block.hitVec);
        AxisAlignedBB bounds=AxisAlignedBB.getBoundingBox(Math.min(start.xCoord,end.xCoord),Math.min(start.yCoord,end.yCoord),Math.min(start.zCoord,end.zCoord),
                Math.max(start.xCoord,end.xCoord),Math.max(start.yCoord,end.yCoord),Math.max(start.zCoord,end.zCoord)).expand(.2,.2,.2);
        List<?> entities=worldObj.getEntitiesWithinAABBExcludingEntity(this,bounds);
        if(entities==null || entities.size()>256){setDead();return;}
        Entity hit=null;Vec3 hitPoint=null;double hitX=0,hitY=0,hitZ=0;
        for(Object value:entities)
        {
            if(!(value instanceof Entity)){setDead();return;}
            Entity candidate=(Entity)value;
            double cx=candidate.posX,cy=candidate.posY,cz=candidate.posZ;
            if(candidate==this || candidate.isDead || !candidate.canBeCollidedWith())continue;
            if(isWolfpackFragment() && age<=2 && candidate==target)continue;
            if(candidate.posX!=cx || candidate.posY!=cy || candidate.posZ!=cz){setDead();return;}
            AxisAlignedBB box=candidate.boundingBox;if(box==null){setDead();return;}
            box=box.expand(.0625,.0625,.0625);
            MovingObjectPosition intersection=box.calculateIntercept(start,end);
            if(intersection!=null && intersection.hitVec==null){setDead();return;}
            double distance=box.isVecInside(start)?0:intersection==null?Double.POSITIVE_INFINITY:start.distanceTo(intersection.hitVec);
            if(distance<closest || (distance==closest && hit==target && candidate!=target)){closest=distance;hit=candidate;hitX=cx;hitY=cy;hitZ=cz;hitPoint=distance==0?start:intersection.hitVec;}
        }
        if(hit!=null)
        {
            if(hit==target)
            {
                impacting=true;
                boolean applied;
                try{applied=source.impactProjectile(this,target,ammunition,hitX,hitY,hitZ);}
                finally{impacting=false;}
                if(applied && ammunition==8 && !wolfpackFragment && hitPoint!=null
                        && target.posX==hitX && target.posY==hitY && target.posZ==hitZ)
                    spawnWolfpackFragments(hitPoint,hitX,hitY,hitZ);
            }
            setDead();return;
        }
        if(block!=null){setDead();return;}
        setPosition(end.xCoord,end.yCoord,end.zCoord);
    }
    /** Split only after a successful authorized hit; no fragments or effects on block impact. */
    private void spawnWolfpackFragments(Vec3 point,double tx,double ty,double tz)
    {
        if(!finite(point.xCoord) || !finite(point.yCoord) || !finite(point.zCoord) || !loaded(point,point))return;
        final double[][] directions={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for(double[] direction:directions)
        {
            if(target.posX!=tx || target.posY!=ty || target.posZ!=tz || !source.mayGuideProjectile(this,target,8)
                    || !loaded(point,point))return;
            EntityTurretShot part=new EntityTurretShot(worldObj,source,target,point,direction[0],direction[1],direction[2]);
            worldObj.spawnEntityInWorld(part);
        }
    }
}
