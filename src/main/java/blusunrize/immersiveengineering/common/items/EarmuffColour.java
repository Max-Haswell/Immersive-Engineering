/* Colour mixing follows Immersive Engineering 1.12.2's earmuff recipe. */
package blusunrize.immersiveengineering.common.items;

import blusunrize.immersiveengineering.common.util.ItemNBTHelper;
import net.minecraft.item.ItemStack;

public final class EarmuffColour {
    public static final String KEY="IE:EarmuffColour";
    // Preserve the uncoloured appearance of existing 1.7.10 earmuffs.
    public static final int DEFAULT=0xffffff;
    private EarmuffColour() {}
    public static int get(ItemStack stack) {
        return stack!=null && ItemNBTHelper.hasKey(stack,KEY) ? ItemNBTHelper.getInt(stack,KEY)&0xffffff : DEFAULT;
    }
    public static void set(ItemStack stack,int colour) { ItemNBTHelper.setInt(stack,KEY,colour&0xffffff); }
    /** Vanilla leather-style brightness-preserving average, including the existing colour. */
    public static int mix(int base,int[] colours) {
        if(colours==null || colours.length==0 || colours.length>8)return base&0xffffff;
        int[] sums={0,0,0}; int brightness=0;
        for(int i=-1;i<colours.length;i++) {
            int c=i<0?base:colours[i];
            int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
            sums[0]+=r;sums[1]+=g;sums[2]+=b;brightness+=Math.max(r,Math.max(g,b));
        }
        int count=colours.length+1;
        int r=sums[0]/count,g=sums[1]/count,b=sums[2]/count;
        int peak=Math.max(r,Math.max(g,b));
        if(peak==0)return 0;
        float target=(float)brightness/count;
        r=Math.min(255,(int)(r*target/peak));g=Math.min(255,(int)(g*target/peak));b=Math.min(255,(int)(b*target/peak));
        return (r<<16)|(g<<8)|b;
    }
}
