import blusunrize.immersiveengineering.client.render.ItemRenderEngineersShield;
import blusunrize.immersiveengineering.common.items.ItemEngineersShield;
import blusunrize.immersiveengineering.api.shader.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.model.obj.WavefrontObject;
import org.lwjgl.opengl.GL11;
public class ShieldRendererTest {
 static void check(boolean b){if(!b)throw new AssertionError(GL11.log.toString());}
 static class Shader implements IShaderItem {public ShaderCase getShaderCase(ItemStack shader,ItemStack stack,String type){return new ShaderCase();}}
 public static void main(String[] args){
  ItemEngineersShield item=new ItemEngineersShield();ItemStack stack=new ItemStack(item);EntityPlayer player=new EntityPlayer();
  ItemRenderEngineersShield renderer=new ItemRenderEngineersShield();GL11.reset();
  renderer.renderItem(ItemRenderType.EQUIPPED_FIRST_PERSON,stack,null,player);
  check(GL11.log.contains("translate:0.38:0.7:0.5") && !GL11.log.contains("translate:-0.6:1.25:-0.4"));
  check(GL11.log.indexOf("render:shield:false:true:true:false")<GL11.log.indexOf("render:shield_glass:true:false:false:true"));
  check(GL11.log.contains("alpha:128:0.01") && GL11.depth && !GL11.blend && GL11.cull && !GL11.alpha);
  player.active=new ItemStack(item);player.count=50;GL11.reset();renderer.renderItem(ItemRenderType.EQUIPPED_FIRST_PERSON,stack,null,player);
  check(GL11.log.contains("translate:-0.6:1.25:-0.4") && GL11.log.contains("rotate:45.0:0.0:1.0:0.0"));
  player.active=new ItemStack(new Object());GL11.reset();renderer.renderItem(ItemRenderType.EQUIPPED_FIRST_PERSON,stack,null,player);
  check(GL11.log.contains("translate:0.38:0.7:0.5"));
  item.shader=new ItemStack(new Shader());item.flash=true;GL11.reset();renderer.renderItem(ItemRenderType.EQUIPPED,stack,null,player);
  check(GL11.log.contains("shader:shield") && GL11.log.contains("shader:flash") && !GL11.log.contains("shader:shield_glass"));
  check(GL11.log.contains("render:shield_glass:true:false:false:true") && GL11.depth && !GL11.blend);
  item.shader=null;WavefrontObject.fail=true;GL11.reset();try{renderer.renderItem(ItemRenderType.INVENTORY,stack);throw new AssertionError();}catch(RuntimeException expected){}
  check(GL11.log.contains("popAttrib") && GL11.log.contains("popMatrix"));WavefrontObject.fail=false;
 }
}
