package net.minecraft.potion; import java.util.*;
public class PotionEffect { private final int id,duration,amplifier; private List<?> curatives=new ArrayList<Object>();
 public PotionEffect(int id,int duration,int amplifier){this.id=id;this.duration=duration;this.amplifier=amplifier;}
 public int getPotionID(){return id;} public int getDuration(){return duration;} public int getAmplifier(){return amplifier;}
 public List<?> getCurativeItems(){return curatives;} public void setCurativeItems(List<?> items){curatives=items;}}
