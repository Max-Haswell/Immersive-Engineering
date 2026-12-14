import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.common.crafting.PortedMineralDeposits;
public class PortedMineralDepositsTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(PortedMineralDeposits.sulfur().equals("dustSulfur"));
  PortedMineralDeposits.register();check(ExcavatorHandler.entries.size()==2);
  ExcavatorHandler.Entry a=ExcavatorHandler.entries.get(0),b=ExcavatorHandler.entries.get(1);
  check(a.name.equals("Cinnabar") && a.weight==15 && a.fail==.1f && a.ores[4].equals("dustSulfur") && a.chances[0]==.75f && a.chances[4]==.05f);
  check(b.name.equals("Silt") && b.weight==25 && b.fail==.05f && b.ores[0].equals("blockClay") && b.ores[1].equals("sand") && b.ores[2].equals("gravel") && b.chances[0]==.5f && b.chances[1]==.3f && b.chances[2]==.2f);
  ApiUtils.existing.add("oreSulfur");check(PortedMineralDeposits.sulfur().equals("oreSulfur"));
  ExcavatorHandler.entries.clear();PortedMineralDeposits.register();check(ExcavatorHandler.entries.get(0).ores[4].equals("oreSulfur"));
 }
}
