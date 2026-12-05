import blusunrize.immersiveengineering.common.blocks.metal.GardenClocheIntegrity;

public class GardenClocheIntegrityTest {
    static class Probe implements GardenClocheIntegrity.PartProbe {
        final boolean[] loaded = {true,true,true};
        final int[] metadata = {3,1,2};
        int calls;
        public boolean isPart(int offset, int meta) { calls++; return loaded[offset] && metadata[offset]==meta; }
    }
    static void check(boolean b) { if (!b) throw new AssertionError(); }
    public static void main(String[] args) {
        Probe p=new Probe();
        check(GardenClocheIntegrity.isIntact(3, 10, 256, p));
        p.loaded[1]=false; check(!GardenClocheIntegrity.isIntact(3,10,256,p)); p.loaded[1]=true;
        p.metadata[2]=1; check(!GardenClocheIntegrity.isIntact(3,10,256,p)); p.metadata[2]=2;
        p.calls=0; check(!GardenClocheIntegrity.isIntact(3,254,256,p) && p.calls==0);
        check(!GardenClocheIntegrity.isIntact(3,-1,256,p));
        check(!GardenClocheIntegrity.isIntact(1,10,256,p));
        p.metadata[0]=0; check(GardenClocheIntegrity.isIntact(0,255,256,p));
        p.loaded[0]=false; check(!GardenClocheIntegrity.isIntact(0,10,256,p));
        check(!GardenClocheIntegrity.isIntact(0,10,256,null));
    }
}
