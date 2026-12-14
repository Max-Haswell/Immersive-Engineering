package blusunrize.immersiveengineering.common.util.compat;

import blusunrize.immersiveengineering.api.tool.RailgunHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Railcraft 1.7.10 ammunition; each optional item is handled independently. */
public final class RailcraftProjectiles {
    private RailcraftProjectiles() {}
    private static boolean add(Item item,int meta,double damage,double gravity,int[][] colors) {
        if(item==null)return false;
        ItemStack stack=new ItemStack(item,1,meta);
        if(RailgunHandler.getProjectileProperties(stack)!=null)return false;
        RailgunHandler.registerProjectileProperties(stack,damage,gravity).setColourMap(colors);
        return true;
    }
    public static boolean hasAny() {
        Item rail=GameRegistry.findItem("Railcraft","part.rail"),rebar=GameRegistry.findItem("Railcraft","part.rebar");
        if(rail!=null)for(int meta:new int[]{0,1,3,4,5})
            if(RailgunHandler.getProjectileProperties(new ItemStack(rail,1,meta))!=null)return true;
        return rebar!=null && RailgunHandler.getProjectileProperties(new ItemStack(rebar,1,0))!=null;
    }
    public static int register() {
        Item rail=GameRegistry.findItem("Railcraft","part.rail"),rebar=GameRegistry.findItem("Railcraft","part.rebar");
        int n=0;
        if(add(rail,0,7,1.25,new int[][]{{0xa4a4a4,0x686868}}))n++;
        if(add(rail,1,6,1.375,new int[][]{{0xa4a4a4,0xa4a4a4,0x686868,0xddb82c,0xc9901f},{0xa4a4a4,0xa4a4a4,0x686868,0xf5cc2d,0xddb82c},{0xa4a4a4,0xa4a4a4,0x686868,0xf5cc2d,0xddb82c},{0xa4a4a4,0xa4a4a4,0x686868,0xddb82c,0xc9901f}}))n++;
        if(add(rail,3,7,1,new int[][]{{0x999999,0xa4a4a4,0xa4a4a4,0xc9901f,0xc9901f,0xba851d}}))n++;
        if(add(rail,4,8,1.375,new int[][]{{0x686868,0x808080,0x808080,0x3e2e60,0x3e2e60,0x31254d}}))n++;
        if(add(rail,5,7,1,new int[][]{{0x999999,0xa4a4a4,0xa4a4a4,0x9a6033,0x9a6033,0xa86938}}))n++;
        int[][] colors=new int[25][];
        colors[0]=new int[]{0x4a2700,0x592f00,0x592f00,0x592f00,0x4a2700};
        int[] light=new int[]{0x572e00,0x673700,0x673700,0x673700,0x572e00};
        for(int i=0;i<8;i++){colors[1+i*3]=light;colors[2+i*3]=light;colors[3+i*3]=colors[0];}
        if(add(rebar,0,7,1.25,colors))n++;
        return n;
    }
}
