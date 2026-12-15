package net.minecraft.entity;
public class Entity { private static int nextId; private final int id=++nextId; public int getEntityId(){return id;} public net.minecraft.world.World worldObj; public double posX,posY,posZ; public boolean isDead; }
