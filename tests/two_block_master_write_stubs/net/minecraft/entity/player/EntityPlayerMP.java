package net.minecraft.entity.player;
public class EntityPlayerMP extends EntityPlayer {
 public final Manager theItemInWorldManager=new Manager();
 public static class Manager {public Object getGameType(){return null;}}
}
