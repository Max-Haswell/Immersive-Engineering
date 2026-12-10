import blusunrize.immersiveengineering.common.items.ShieldUseTracker;
public class ShieldUseTrackerTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args) {
  ShieldUseTracker<Object,Object> t=new ShieldUseTracker<Object,Object>();Object p=new Object(),q=new Object(),shield=new Object(),other=new Object(), world=new Object();
  check(!t.ready(p,shield,world,10,72000,5));
  t.record(p,shield,world,10,71996);check(!t.ready(p,shield,world,10,72000,5));
  t.record(p,shield,world,11,71995);check(t.ready(p,shield,world,11,72000,5));
  check(!t.ready(p,shield,new Object(),11,72000,5));
  check(!t.ready(p,other,world,11,72000,5) && !t.ready(q,shield,world,11,72000,5));
  check(!t.ready(p,shield,world,12,72000,5) && !t.ready(p,shield,world,10,72000,5));
  t.clear(p);check(!t.ready(p,shield,world,11,72000,5));
  t.record(p,shield,world,12,0);check(!t.ready(p,shield,world,12,72000,5));
  t.record(p,shield,world,13,72001);check(!t.ready(p,shield,world,13,72000,5));
 }
}
