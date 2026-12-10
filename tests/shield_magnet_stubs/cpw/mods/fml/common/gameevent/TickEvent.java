package cpw.mods.fml.common.gameevent;
public class TickEvent { public enum Phase { START, END } public static class PlayerTickEvent { public cpw.mods.fml.relauncher.Side side; public Phase phase; public net.minecraft.entity.player.EntityPlayer player; public PlayerTickEvent(cpw.mods.fml.relauncher.Side s,Phase p,net.minecraft.entity.player.EntityPlayer e){side=s;phase=p;player=e;} } }
