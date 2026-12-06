package blusunrize.immersiveengineering.common.items; import net.minecraft.item.ItemStack;
public class ItemEngineersShield {public ItemStack shader;public boolean flash,shock;public ItemStack getShaderItem(ItemStack s){return shader;}public String getShaderType(){return "shield";}
 public Upgrades getUpgrades(ItemStack s){return new Upgrades();}public class Upgrades {public boolean getBoolean(String s){return s.equals("flash")?flash:shock;}}}
