package cpw.mods.fml.relauncher;
public class ReflectionHelper {
 @SuppressWarnings("unchecked") public static <T,E> T getPrivateValue(Class<? super E> type,E instance,String... names) {
  try {java.lang.reflect.Field field=type.getDeclaredField(names[0]);field.setAccessible(true);return (T)field.get(instance);} catch(Exception ex){throw new RuntimeException(ex);}
 }
}
