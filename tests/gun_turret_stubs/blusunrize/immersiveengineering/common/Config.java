package blusunrize.immersiveengineering.common;
public class Config {
 public static int shot=80,idle=0,normalRange=16,shortRange=8;
 public static java.util.Map<String,Double> damage=new java.util.HashMap<String,Double>();
 public static double getDouble(String key){Double v=damage.get(key);return v!=null?v:(key.equals("gun_turret_damage_buckshot")||key.equals("gun_turret_damage_wolfpack_part"))?2:4;}
 public static int getInt(String key){return key.equals("gun_turret_range_normal")?normalRange:key.equals("gun_turret_range_short")?shortRange:key.equals("gun_turret_shot_rf")?shot:key.equals("gun_turret_idle_rf")?idle:0;}
}
