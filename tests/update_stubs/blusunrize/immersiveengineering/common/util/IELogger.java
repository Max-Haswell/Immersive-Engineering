package blusunrize.immersiveengineering.common.util;
public class IELogger {
 public static Object message; public static String level;
 public static void info(Object text) { level="INFO";message=text; }
 public static void warn(Object text) { level="WARN";message=text; }
}
