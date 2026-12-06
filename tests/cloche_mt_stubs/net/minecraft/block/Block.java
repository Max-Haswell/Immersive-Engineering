package net.minecraft.block;
public class Block { public static Block getBlockFromItem(Object item){return item instanceof Block ? (Block)item : null;} }
