/* Inspired by the IE 1.12.2 mixer bubble and fluid splash particles. */
package blusunrize.immersiveengineering.client.fx;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;

/** Short-lived client visual only. Does not place fluids or change the world. */
public final class EntityFXMixer extends EntityFX
{
    private final boolean bubble;
    public EntityFXMixer(World world,FluidStack fluid,double x,double y,double z,boolean bubble)
    {
        super(world,x,y,z,0,0,0);
        this.bubble=bubble;
        this.noClip=true;
        this.particleMaxAge=bubble ? 12 : 8;
        this.particleScale=bubble ? .35f : .25f;
        this.motionX=(world.rand.nextFloat()-.5)*.012;
        this.motionY=bubble ? .008 : .035;
        this.motionZ=(world.rand.nextFloat()-.5)*.012;
        if (bubble) this.setParticleTextureIndex(32);
        else
        {
            this.particleIcon=fluid.getFluid().getIcon(fluid);
            int color=fluid.getFluid().getColor(fluid);
            this.particleRed=(color>>16&255)/255f;
            this.particleGreen=(color>>8&255)/255f;
            this.particleBlue=(color&255)/255f;
        }
    }
    @Override public int getFXLayer(){return bubble ? 0 : 1;}
    @Override public void onUpdate()
    {
        prevPosX=posX; prevPosY=posY; prevPosZ=posZ;
        if (++particleAge>=particleMaxAge) { setDead(); return; }
        motionY+=bubble ? .001 : -.008;
        setPosition(posX+motionX,posY+motionY,posZ+motionZ);
        motionX*=.85; motionY*=.85; motionZ*=.85;
    }
}
