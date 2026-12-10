package net.minecraft.entity.player;
import java.util.UUID;
import net.minecraft.item.ItemStack;
public class EntityPlayer {
 public final UUID id=UUID.randomUUID(); public boolean alive=true,using;
 public final Inventory inventory=new Inventory(); public final Container inventoryContainer=new Container(); public Container openContainer=inventoryContainer;
 public UUID getUniqueID(){return id;} public boolean isEntityAlive(){return alive;} public boolean isUsingItem(){return using;}
 public static class Inventory { public int currentItem; public ItemStack[] mainInventory=new ItemStack[36]; public ItemStack cursor; public int dirty; public ItemStack getItemStack(){return cursor;} public void markDirty(){dirty++;} }
 public static class Container { public int sent; public void detectAndSendChanges(){sent++;} }
}
