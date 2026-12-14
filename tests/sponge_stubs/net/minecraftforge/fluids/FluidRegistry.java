package net.minecraftforge.fluids;
import java.util.*;
public class FluidRegistry { public static Fluid WATER=new Fluid(); public static final Map<String,Fluid> fluids=new HashMap<String,Fluid>(); public static Fluid getFluid(String name){return fluids.get(name);} }
