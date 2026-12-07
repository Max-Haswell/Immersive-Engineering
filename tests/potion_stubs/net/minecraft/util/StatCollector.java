package net.minecraft.util;
public class StatCollector {
 public static String translateToLocal(String s){return s;}
 public static String translateToLocalFormatted(String key,Object... args){return key+":"+args[0];}
}
