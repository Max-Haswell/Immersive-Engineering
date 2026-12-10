import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacerSearch;
import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacerSearch.Pos;
import blusunrize.immersiveengineering.common.blocks.fluidplacer.FluidPlacerSearch.Cell;

public class FluidPlacerSearchTest {
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    static Pos p(int x,int y,int z) { return new Pos(x,y,z); }
    static boolean[] sides(boolean down,boolean up,boolean north,boolean south,boolean west,boolean east) { return new boolean[]{down,up,north,south,west,east}; }
    public static void main(String[] args) {
        FluidPlacerSearch s=new FluidPlacerSearch(p(0,5,0),10,4,100,sides(true,true,true,false,false,false));
        FluidPlacerSearch.Probe space=new FluidPlacerSearch.Probe() { public Cell inspect(Pos pos) { return Cell.SPACE; } };
        Pos first=s.next(space,1); check(first.equals(p(0,4,0)) && s.hasPending());
        check(s.next(space,1)==null); s.finish(true);
        check(s.next(space,1).equals(p(0,3,0))); s.finish(false);
        check(s.next(space,1).equals(p(0,4,-1))); s.finish(false);
        check(s.visitedCount()<=100);
        s=new FluidPlacerSearch(p(0,5,0),10,4,100,sides(false,true,true,false,false,false));
        final int[] checks={0};
        FluidPlacerSearch.Probe fluidThenBlocked=new FluidPlacerSearch.Probe() {
            public Cell inspect(Pos pos) { checks[0]++; return pos.equals(p(0,5,-1)) ? Cell.SAME_FLUID : Cell.BLOCKED; }
        };
        check(s.next(fluidThenBlocked,1)==null && checks[0]==1 && !s.isExhausted());
        check(s.next(fluidThenBlocked,100)==null && s.isExhausted());
        check(checks[0]>1);
        s=new FluidPlacerSearch(p(0,5,0),10,4,100,sides(false,false,true,false,false,false));
        check(s.next(new FluidPlacerSearch.Probe(){ public Cell inspect(Pos pos){ return Cell.BLOCKED; } },100)==null);
        check(s.isExhausted() && s.visitedCount()==2); // No traversal through a denied/unloaded position.
        s=new FluidPlacerSearch(p(0,0,0),1,4,4,sides(true,true,true,true,true,true));
        check(s.visitedCount()==4); check(s.next(space,1).y==0); s.finish(true); check(s.visitedCount()==4);
        s=new FluidPlacerSearch(p(Integer.MAX_VALUE,0,0),1,2,10,sides(false,false,false,false,false,true));
        check(s.isExhausted());
        final FluidPlacerSearch guarded=new FluidPlacerSearch(p(0,5,0),10,4,100,sides(false,false,true,true,false,false));
        FluidPlacerSearch.Probe recursive=new FluidPlacerSearch.Probe() { public Cell inspect(Pos pos) {
            check(guarded.next(this,100)==null && !guarded.isExhausted());
            try { guarded.finish(true); throw new AssertionError(); } catch(IllegalStateException expected) {}
            return Cell.SPACE;
        }};
        check(guarded.next(recursive,1).equals(p(0,5,-1)) && guarded.hasPending());
        guarded.finish(false); check(guarded.next(space,1).equals(p(0,5,1))); guarded.finish(false);
        final FluidPlacerSearch throwsProbe=new FluidPlacerSearch(p(0,5,0),10,4,100,sides(false,false,true,true,false,false));
        try { throwsProbe.next(new FluidPlacerSearch.Probe(){ public Cell inspect(Pos pos) { throw new RuntimeException(); } },1); throw new AssertionError(); } catch(RuntimeException expected) {}
        check(throwsProbe.next(space,1).equals(p(0,5,1))); throwsProbe.finish(false);
        try { s.finish(true); throw new AssertionError(); } catch(IllegalStateException expected) {}
        try { new FluidPlacerSearch(p(0,0,0),1,65,10,new boolean[6]); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
    }
}
