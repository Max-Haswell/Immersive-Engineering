package blusunrize.immersiveengineering.common;
public class Config {
 public static int shot=80,idle=0;
 public static int getInt(String key){return key.equals("gun_turret_shot_rf")?shot:key.equals("gun_turret_idle_rf")?idle:0;}
}
