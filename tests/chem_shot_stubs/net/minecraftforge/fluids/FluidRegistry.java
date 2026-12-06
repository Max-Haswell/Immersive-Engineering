package net.minecraftforge.fluids; public class FluidRegistry {
 public static Fluid water=new Fluid("water"); public static Fluid getFluid(String s){return "water".equals(s)?water:null;}
 public static int getFluidID(Fluid f){return f==water?1:0;} public static Fluid getFluid(int id){return id==1?water:null;}
}
