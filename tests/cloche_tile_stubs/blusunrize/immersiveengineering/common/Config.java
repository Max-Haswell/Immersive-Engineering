package blusunrize.immersiveengineering.common;
public class Config { public static int duration=6000; public static int getInt(String key){return "cloche_consumption".equals(key)?8:"cloche_duration".equals(key)?duration:250;} }
