package net.minecraft.util;
public class MovingObjectPosition { public enum MovingObjectType {ENTITY,BLOCK}; public MovingObjectType typeOfHit; public net.minecraft.entity.Entity entityHit; public int blockX,blockY,blockZ,sideHit; }
