package blusunrize.immersiveengineering.common;
import java.util.*;
public class IERecipes {public static final List<String> names=new ArrayList<String>();public static final List<Object[]> args=new ArrayList<Object[]>();public static void addOreDictAlloyingRecipe(String out,int count,String base,int time,int energy,Object... ingredients){names.add(out);args.add(new Object[]{count,base,time,energy,ingredients});}}
