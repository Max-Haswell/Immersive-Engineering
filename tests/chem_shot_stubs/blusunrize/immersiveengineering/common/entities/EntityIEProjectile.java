package blusunrize.immersiveengineering.common.entities;
import net.minecraft.entity.Entity; import net.minecraft.entity.EntityLivingBase; import net.minecraft.nbt.NBTTagCompound; import net.minecraft.util.MovingObjectPosition; import net.minecraft.world.World;
public abstract class EntityIEProjectile extends Entity {
 public World worldObj;public double posX,posY,posZ;public Entity shooter;public Watcher dataWatcher=new Watcher();
 public EntityIEProjectile(World w){worldObj=w;} public EntityIEProjectile(World w,double x,double y,double z,double a,double b,double c){this(w);}
 public EntityIEProjectile(World w,EntityLivingBase e,double a,double b,double c){this(w);shooter=e;}
 protected void entityInit(){} public void writeEntityToNBT(NBTTagCompound n){} public void readEntityFromNBT(NBTTagCompound n){}
 public double getGravity(){return 0;}public boolean canIgnite(){return false;}public void onEntityUpdate(){} public void onImpact(MovingObjectPosition m){}
 public Entity getShooter(){return shooter;}public boolean isBurning(){return fire>0;}
 public static class Watcher {int value; public void addObject(int i,Object o){} public void updateObject(int i,Object o){value=(Integer)o;} public int getWatchableObjectInt(int i){return value;}}
}
