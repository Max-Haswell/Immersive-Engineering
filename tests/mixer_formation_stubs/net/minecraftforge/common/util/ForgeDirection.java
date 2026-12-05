package net.minecraftforge.common.util;
public enum ForgeDirection {
 DOWN,UP,NORTH,SOUTH,WEST,EAST,UNKNOWN;
 public static ForgeDirection getOrientation(int value){return values()[value];}
 public ForgeDirection getOpposite(){switch(this){case DOWN:return UP;case UP:return DOWN;case NORTH:return SOUTH;case SOUTH:return NORTH;case WEST:return EAST;case EAST:return WEST;default:return UNKNOWN;}}
}
