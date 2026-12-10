package blusunrize.immersiveengineering.common;
public class Config {
 public static int field=0,shock=512; public static double damage=6;
 public static int getInt(String key){return key.equals("tesla_prototype_field_rf")?field:key.equals("tesla_prototype_shock_rf")?shock:0;}
 public static double getDouble(String key){return damage;}
}
