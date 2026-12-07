package net.minecraft.potion;
public class Potion {
 public final int id; private Potion(int id){this.id=id;}
 public static final Potion moveSpeed=new Potion(1),heal=new Potion(3),poison=new Potion(4),regeneration=new Potion(5),damageBoost=new Potion(6),waterBreathing=new Potion(8),nightVision=new Potion(7),moveSlowdown=new Potion(9),harm=new Potion(10),invisibility=new Potion(11),weakness=new Potion(12);
}
