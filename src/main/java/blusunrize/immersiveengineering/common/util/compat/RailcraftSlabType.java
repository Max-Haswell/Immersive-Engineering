package blusunrize.immersiveengineering.common.util.compat;

import java.lang.reflect.Method;

/** No Railcraft classes are linked; unknown or broken slab implementations fail closed. */
public final class RailcraftSlabType {
    private RailcraftSlabType() {}
    public static boolean isSingleSteel(Object slab,Method isDouble,Method bottom) {
        if(slab==null || isDouble==null || bottom==null)return false;
        try {
            Object doubled=isDouble.invoke(slab);
            if(!(doubled instanceof Boolean) || ((Boolean)doubled).booleanValue())return false;
            Object material=bottom.invoke(slab);
            return material!=null && "STEEL".equals(material.toString());
        } catch(Exception failure) { return false; }
    }
}
