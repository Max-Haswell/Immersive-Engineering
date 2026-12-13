import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockMachineLayout;

public final class TwoBlockMachineLayoutTest {
    static void check(boolean b) { if(!b)throw new AssertionError(); }
    static void pos(TwoBlockMachineLayout.Position p,int x,int y,int z) { check(p!=null && p.x==x && p.y==y && p.z==z); }
    static void eq(float[] a,float[] b){check(java.util.Arrays.equals(a,b));}
    public static void main(String[] args) {
        int[][] steps={{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}};
        float[][] tesla={
          {.125f,.125f,.125f,.875f,1,.875f},{.125f,0,.125f,.875f,.875f,.875f},
          {.125f,.125f,.125f,.875f,.875f,1},{.125f,.125f,0,.875f,.875f,.875f},
          {.125f,.125f,.125f,1,.875f,.875f},{0,.125f,.125f,.875f,.875f,.875f}};
        float[][] turret={
          {.125f,.0625f,.125f,.875f,.875f,1},{.125f,.0625f,0,.875f,.875f,.875f},
          {.125f,.0625f,.125f,1,.875f,.875f},{0,.0625f,.125f,.875f,.875f,.875f}};
        for(int facing=0;facing<6;facing++) {
            int[] d=steps[facing];TwoBlockMachineLayout t=TwoBlockMachineLayout.tesla(7,50,-9,facing,256);
            check(t!=null && t.facing()==facing);pos(t.base(),7,50,-9);pos(t.dummy(),7+d[0],50+d[1],-9+d[2]);
            pos(TwoBlockMachineLayout.baseFromDummy(t.dummy().x,t.dummy().y,t.dummy().z,facing,false,256),7,50,-9);
            eq(t.dummyBounds(),tesla[facing]);float[] altered=t.dummyBounds();altered[0]=8;eq(t.dummyBounds(),tesla[facing]);
            double[] centre=t.teslaPointFromUpright(.5,.5,.5);for(int axis=0;axis<3;axis++)check(centre[axis]==.5);
            double[] tip=t.teslaPointFromUpright(.5,1.875,.5);for(int axis=0;axis<3;axis++)check(Math.abs(tip[axis]-(.5+1.375*d[axis]))<1e-12);
            check(t.teslaPointFromUpright(Double.NaN,0,0)==null && t.teslaPointFromUpright(0,Double.POSITIVE_INFINITY,0)==null);
            double[] origin=t.teslaArcOrigin();for(int axis=0;axis<3;axis++)check(Math.abs(origin[axis]-(.5+1.125*d[axis]))<1e-12);
            if(facing<2)check(TwoBlockMachineLayout.turret(7,50,-9,facing,256)==null);
            else {
                TwoBlockMachineLayout g=TwoBlockMachineLayout.turret(7,50,-9,facing,256);
                pos(g.dummy(),7,51,-9);pos(TwoBlockMachineLayout.baseFromDummy(7,51,-9,facing,true,256),7,50,-9);
                eq(g.dummyBounds(),turret[facing-2]);
                try{g.teslaArcOrigin();throw new AssertionError();}catch(IllegalStateException expected){}
                try{g.teslaPointFromUpright(0,0,0);throw new AssertionError();}catch(IllegalStateException expected){}
            }
        }
        check(TwoBlockMachineLayout.tesla(0,0,0,0,256)==null);
        check(TwoBlockMachineLayout.tesla(0,255,0,1,256)==null);
        check(TwoBlockMachineLayout.turret(0,255,0,2,256)==null);
        check(TwoBlockMachineLayout.tesla(Integer.MAX_VALUE,3,0,5,256)==null);
        check(TwoBlockMachineLayout.tesla(Integer.MIN_VALUE,3,0,4,256)==null);
        check(TwoBlockMachineLayout.tesla(0,3,Integer.MAX_VALUE,3,256)==null);
        check(TwoBlockMachineLayout.baseFromDummy(Integer.MIN_VALUE,3,0,5,false,256)==null);
        check(TwoBlockMachineLayout.baseFromDummy(0,0,0,2,true,256)==null);
        check(TwoBlockMachineLayout.tesla(0,3,0,-1,256)==null && TwoBlockMachineLayout.tesla(0,3,0,6,256)==null);
        check(TwoBlockMachineLayout.turret(0,3,0,2,0)==null && TwoBlockMachineLayout.turret(0,-1,0,2,256)==null);
    }
}
