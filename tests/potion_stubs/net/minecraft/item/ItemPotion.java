package net.minecraft.item;
import java.util.List;
import java.util.Collections;
public class ItemPotion extends Item {
 public List<?> getEffects(int meta){return meta>=101 && meta<=108 ? Collections.singletonList(meta) : null;}
}
