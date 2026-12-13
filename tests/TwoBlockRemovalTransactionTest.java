import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockRemovalTransaction;
import blusunrize.immersiveengineering.common.blocks.metal.TwoBlockPlacementTransaction;

public final class TwoBlockRemovalTransactionTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static final class Fake implements TwoBlockRemovalTransaction.Operations {
  int mask=3,foreign,permissionCalls,removalCalls,dropCalls,denyAt=-1,mutateAt=-1,failPart=-1,throwPart=-1;
  boolean validActor=true,dropResult=true,dropThrows;String order="";Runnable permissionHook,removeHook,dropHook;
  public boolean valid(int expected){return validActor && foreign==0 && mask==expected;}
  public boolean permitted(int part){permissionCalls++;if(permissionHook!=null)permissionHook.run();if(permissionCalls==mutateAt)foreign=1;return permissionCalls!=denyAt;}
  public boolean remove(int part){removalCalls++;order+=part;mask&=~(1<<part);if(removeHook!=null)removeHook.run();if(part==throwPart)throw new IllegalStateException();return part!=failPart;}
  public boolean drop(){dropCalls++;if(dropHook!=null)dropHook.run();if(dropThrows)throw new IllegalStateException();return dropResult;}
 }
 static void expect(TwoBlockRemovalTransaction.Result a,TwoBlockRemovalTransaction.Result b){check(a==b);}
 public static void main(String[] args){
  TwoBlockRemovalTransaction tx=new TwoBlockRemovalTransaction();
  Fake ok=new Fake();expect(tx.remove(ok,true),TwoBlockRemovalTransaction.Result.REMOVED);check(ok.mask==0 && ok.order.equals("10") && ok.permissionCalls==6 && ok.dropCalls==1);
  Fake creative=new Fake();expect(tx.remove(creative,false),TwoBlockRemovalTransaction.Result.REMOVED);check(creative.mask==0 && creative.dropCalls==0);
  for(int call=1;call<=6;call++){
   Fake deny=new Fake();deny.denyAt=call;expect(tx.remove(deny,true),call<=2?TwoBlockRemovalTransaction.Result.REJECTED:TwoBlockRemovalTransaction.Result.UNCERTAIN);
   check(deny.dropCalls==0 && deny.removalCalls==(call<=2?0:call<=4?1:2));
   Fake changed=new Fake();changed.mutateAt=call;expect(tx.remove(changed,true),call<=2?TwoBlockRemovalTransaction.Result.REJECTED:TwoBlockRemovalTransaction.Result.UNCERTAIN);check(changed.dropCalls==0);
  }
  for(int part=0;part<2;part++){
   Fake failed=new Fake();failed.failPart=part;expect(tx.remove(failed,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(failed.dropCalls==0 && failed.order.equals(part==1?"1":"10"));
   Fake threw=new Fake();threw.throwPart=part;expect(tx.remove(threw,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(threw.dropCalls==0);
  }
  Fake replacement=new Fake();replacement.removeHook=new Runnable(){public void run(){replacement.foreign=1;}};expect(tx.remove(replacement,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(replacement.order.equals("1") && replacement.dropCalls==0);
  Fake dropFail=new Fake();dropFail.dropResult=false;expect(tx.remove(dropFail,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(dropFail.mask==0 && dropFail.dropCalls==1);
  Fake changedAfterDrop=new Fake();changedAfterDrop.dropHook=new Runnable(){public void run(){changedAfterDrop.foreign=1;}};expect(tx.remove(changedAfterDrop,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(changedAfterDrop.dropCalls==1);
  Fake nestedDrop=new Fake();nestedDrop.dropHook=new Runnable(){public void run(){expect(new TwoBlockRemovalTransaction().remove(new Fake(),true),TwoBlockRemovalTransaction.Result.REJECTED);}};expect(tx.remove(nestedDrop,true),TwoBlockRemovalTransaction.Result.REMOVED);
  Fake dropThrow=new Fake();dropThrow.dropThrows=true;expect(tx.remove(dropThrow,true),TwoBlockRemovalTransaction.Result.UNCERTAIN);check(dropThrow.dropCalls==1);
  Fake actor=new Fake();actor.permissionHook=new Runnable(){public void run(){actor.validActor=false;}};expect(tx.remove(actor,true),TwoBlockRemovalTransaction.Result.REJECTED);check(actor.removalCalls==0);
  Fake throwsBefore=new Fake();throwsBefore.permissionHook=new Runnable(){public void run(){throw new IllegalStateException();}};expect(tx.remove(throwsBefore,true),TwoBlockRemovalTransaction.Result.REJECTED);
  Fake recursive=new Fake();final int[] nested={0};recursive.permissionHook=new Runnable(){public void run(){Fake inner=new Fake();expect(new TwoBlockRemovalTransaction().remove(inner,true),TwoBlockRemovalTransaction.Result.REJECTED);check(inner.removalCalls==0);nested[0]++;}};
  expect(tx.remove(recursive,true),TwoBlockRemovalTransaction.Result.REMOVED);check(nested[0]==6);
  Fake cross=new Fake();final int[] writes={0};
  final TwoBlockPlacementTransaction.Operations placeOps=new TwoBlockPlacementTransaction.Operations(){
   public boolean valid(int mask){return true;} public boolean permitted(int part){return true;}
   public boolean place(int part){writes[0]++;return true;} public boolean finish(){return true;} public boolean rollback(int part){return true;}
  };
  cross.permissionHook=new Runnable(){public void run(){check(new TwoBlockPlacementTransaction().place(placeOps)==TwoBlockPlacementTransaction.Result.REJECTED);}};
  expect(tx.remove(cross,true),TwoBlockRemovalTransaction.Result.REMOVED);check(writes[0]==0);
  final Fake inverse=new Fake();
  TwoBlockPlacementTransaction.Operations inverseOps=new TwoBlockPlacementTransaction.Operations(){
   public boolean valid(int mask){return true;} public boolean permitted(int part){expect(new TwoBlockRemovalTransaction().remove(inverse,true),TwoBlockRemovalTransaction.Result.REJECTED);return true;}
   public boolean place(int part){return true;}public boolean finish(){return true;}public boolean rollback(int part){return true;}
  };
  check(new TwoBlockPlacementTransaction().place(inverseOps)==TwoBlockPlacementTransaction.Result.PLACED && inverse.removalCalls==0);
  Fake after=new Fake();expect(tx.remove(after,true),TwoBlockRemovalTransaction.Result.REMOVED);
  expect(tx.remove(null,true),TwoBlockRemovalTransaction.Result.REJECTED);
 }
}
