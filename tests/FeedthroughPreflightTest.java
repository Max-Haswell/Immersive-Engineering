import blusunrize.immersiveengineering.common.blocks.feedthrough.FeedthroughPreflight;
public class FeedthroughPreflightTest {
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    static boolean ok(int facing,int opposite,Object type,Object other,boolean full,boolean tile,boolean render,String[] a,String[] b) {
        return FeedthroughPreflight.accepts(facing,opposite,type,other,full,tile,render,"first","second",a,b);
    }
    public static void main(String[] args) {
        String[] none={}, a={"remoteA"}, b={"remoteB"};
        Object broken=new Object(){@Override public boolean equals(Object other){throw new IllegalStateException();}};
        check(!ok(2,3,broken,broken,true,false,true,none,none));
        for(int i=0;i<6;i++) check(ok(i,FeedthroughPreflight.opposite(i),"lv","lv",true,false,true,a,b));
        check(ok(2,3,"lv","lv",true,false,true,none,none));
        check(!ok(-1,0,"lv","lv",true,false,true,a,b));
        check(!ok(2,2,"lv","lv",true,false,true,a,b));
        check(!ok(2,3,"lv","mv",true,false,true,a,b));
        check(!ok(2,3,"lv","lv",false,false,true,a,b));
        check(!ok(2,3,"lv","lv",true,true,true,a,b));
        check(!ok(2,3,"lv","lv",true,false,false,a,b));
        check(!ok(2,3,"lv","lv",true,false,true,new String[]{"remoteA","remoteB"},b));
        check(!ok(2,3,"lv","lv",true,false,true,new String[]{"second"},none));
        check(!ok(2,3,"lv","lv",true,false,true,a,a));
        check(!ok(2,3,"lv","lv",true,false,true,new String[]{null},b));
        check(!ok(2,3,"lv","lv",true,false,true,null,b));
    }
}
