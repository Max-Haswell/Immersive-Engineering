import blusunrize.immersiveengineering.common.blocks.turret.TurretVisualAim;

public final class TurretVisualAimTest {
    private static void check(double dx,double dz) {
        double angle=Math.toRadians(TurretVisualAim.yaw(dx,dz));
        double length=Math.sqrt(dx*dx+dz*dz);
        if(Math.abs(-Math.sin(angle)-dx/length)>1e-6 || Math.abs(-Math.cos(angle)-dz/length)>1e-6)
            throw new AssertionError("yaw does not point at target");
    }
    private static void checkPitch(double dx,double dy,double dz) {
        double pitch=Math.toRadians(TurretVisualAim.pitch(dx,dy,dz));
        double expected=dy/Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(Math.abs(Math.sin(pitch)-expected)>1e-6) throw new AssertionError("pitch does not point at target");
    }
    public static void main(String[] args) {
        if(TurretVisualAim.recoil(5,0)!=0 || TurretVisualAim.recoil(4,0)!=.5f || TurretVisualAim.recoil(3,0)!=1f
                || Math.abs(TurretVisualAim.recoil(2,0)-2f/3f)>1e-6 || Math.abs(TurretVisualAim.recoil(1,0)-1f/3f)>1e-6
                || TurretVisualAim.recoil(0,0)!=0 || TurretVisualAim.recoil(6,0)!=0)throw new AssertionError("recoil cycle");
        if(TurretVisualAim.recoil(5,.5f)!=.25f || TurretVisualAim.recoil(5,Float.NaN)!=0
                || TurretVisualAim.recoil(5,-1)!=0 || TurretVisualAim.recoil(5,2)!=.5f)throw new AssertionError("recoil interpolation");
        if(Math.abs(TurretVisualAim.projectileExit(0,1,0,true)-1.501)>1e-9
                || Math.abs(TurretVisualAim.projectileExit(0,1,0,false)-.501)>1e-9
                || Math.abs(TurretVisualAim.projectileExit(1,1,0,true)-.501)>1e-9
                || Math.abs(TurretVisualAim.projectileExit(.5,1,0,true)-1.002)>1e-9
                || !Double.isNaN(TurretVisualAim.projectileExit(0,0,0,true))) throw new AssertionError("pair ray exit");
        check(0,-1);check(1,0);check(0,1);check(-1,0);check(5,-3);check(-7,2);
        checkPitch(0,0,-1);checkPitch(1,1,0);checkPitch(0,-1,1);checkPitch(0,1,0);checkPitch(0,-1,0);
        if(Math.abs(TurretVisualAim.step(179,-179,true)+180)>1e-5) throw new AssertionError("yaw wrap");
        if(Math.abs(Math.abs(TurretVisualAim.interpolate(179,-179,.5f))-180)>1e-5) throw new AssertionError("interpolation wrap");
        if(TurretVisualAim.interpolate(20,40,-1)!=20 || TurretVisualAim.interpolate(20,40,2)!=40) throw new AssertionError("partial clamp");
        if(TurretVisualAim.step(Float.NaN,Float.POSITIVE_INFINITY,true)!=0) throw new AssertionError("invalid angle");
        float idle=90;for(int i=0;i<50;i++)idle=TurretVisualAim.step(idle,0,false);
        if(idle!=0)throw new AssertionError("idle return");
        if(TurretVisualAim.pitch(Double.NaN,1,1)!=0 || TurretVisualAim.pitch(1,Double.POSITIVE_INFINITY,0)!=0) throw new AssertionError("invalid pitch");
        if(TurretVisualAim.yaw(0,0)!=0 || TurretVisualAim.yaw(Double.NaN,1)!=0 || TurretVisualAim.yaw(1,Double.POSITIVE_INFINITY)!=0)
            throw new AssertionError("invalid coordinates");
    }
}
