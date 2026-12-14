package blusunrize.immersiveengineering.api.tool;
import java.util.*;
public class ExcavatorHandler {
 public static class Entry {public String name;public int weight;public float fail;public String[] ores;public float[] chances;}
 public static List<Entry> entries=new ArrayList<Entry>();
 public static void addMineral(String name,int weight,float fail,String[] ores,float[] chances){Entry e=new Entry();e.name=name;e.weight=weight;e.fail=fail;e.ores=ores;e.chances=chances;entries.add(e);}
}
