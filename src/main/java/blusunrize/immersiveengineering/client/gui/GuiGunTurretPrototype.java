package blusunrize.immersiveengineering.client.gui;

import java.util.ArrayList;
import blusunrize.immersiveengineering.client.ClientUtils;
import blusunrize.immersiveengineering.common.blocks.metal.TileEntityGunTurretPrototype;
import blusunrize.immersiveengineering.common.gui.ContainerGunTurretPrototype;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import org.lwjgl.input.Keyboard;

/** 1.7.10 interface for the experimental one-block turret. */
public final class GuiGunTurretPrototype extends GuiContainer
{
    private final TileEntityGunTurretPrototype tile;
    private GuiButton power,energy,range,redstone,filter,output,animals,neutrals,pageButton,addName,removeName;
    private int page;
    private GuiTextField targetName;
    public GuiGunTurretPrototype(InventoryPlayer player,TileEntityGunTurretPrototype tile)
    {super(new ContainerGunTurretPrototype(player,tile));this.tile=tile;ySize=224;}
    @Override public void initGui()
    {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        power=new GuiButton(0,guiLeft+8,guiTop+6,35,18,"");energy=new GuiButton(1,guiLeft+46,guiTop+6,35,18,"");
        range=new GuiButton(2,guiLeft+84,guiTop+6,35,18,"");redstone=new GuiButton(3,guiLeft+122,guiTop+6,35,18,"");
        filter=new GuiButton(4,guiLeft+122,guiTop+57,45,18,"");
        output=new GuiButton(7,guiLeft+8,guiTop+31,30,18,"");
        animals=new GuiButton(9,guiLeft+122,guiTop+31,21,18,"");
        neutrals=new GuiButton(10,guiLeft+146,guiTop+31,21,18,"");
        pageButton=new GuiButton(8,guiLeft+88,guiTop+57,30,18,"");
        buttonList.add(power);buttonList.add(energy);buttonList.add(range);buttonList.add(redstone);buttonList.add(filter);buttonList.add(output);buttonList.add(animals);buttonList.add(neutrals);buttonList.add(pageButton);
        addName=new GuiButton(5,guiLeft+122,guiTop+78,21,18,"+");removeName=new GuiButton(6,guiLeft+146,guiTop+78,21,18,"-");
        buttonList.add(addName);buttonList.add(removeName);
        targetName=new GuiTextField(fontRendererObj,guiLeft+8,guiTop+80,108,14);targetName.setMaxStringLength(32);
    }
    @Override public void onGuiClosed(){Keyboard.enableRepeatEvents(false);super.onGuiClosed();}
    private static String label(String key){return StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype."+key);}
    private void send(int value){mc.playerController.sendEnchantPacket(inventorySlots.windowId,value);}
    @Override protected void actionPerformed(GuiButton button)
    {
        if(button.id==8){page=1-page;return;}
        if((button.id>=0 && button.id<=4) || button.id==7 || button.id==9 || button.id==10){send(button.id);return;}
        if(button.id==5 || button.id==6)
        {
            if(tile.isEnabled())return;
            String name=targetName.getText();if(name.length()==0 || !name.equals(name.trim()))return;
            send(23);
            for(int i=0;i<name.length();i++){int c=name.charAt(i);for(int shift=12;shift>=0;shift-=4)send(32+((c>>shift)&15));}
            send(button.id==5?21:22);
        }
    }
    @Override protected void keyTyped(char character,int key)
    {
        if(targetName!=null && targetName.isFocused() && (key==28 || key==156))
        {actionPerformed(isShiftKeyDown()?removeName:addName);return;}
        if(targetName!=null && targetName.textboxKeyTyped(character,key))return;
        super.keyTyped(character,key);
    }
    @Override protected void mouseClicked(int x,int y,int button)
    {
        super.mouseClicked(x,y,button);
        if(targetName!=null)
        {
            targetName.mouseClicked(x,y,button);
            int lx=x-guiLeft,ly=y-guiTop;
            if(button==0 && lx>=8 && lx<168 && ly>=98 && ly<130)
            {
                int index=page*8+(ly-98)/8*2+(lx-8)/80;
                String name=((ContainerGunTurretPrototype)inventorySlots).getDisplayTargetName(index);
                if(!name.isEmpty()){targetName.setText(name);targetName.setFocused(true);}
            }
        }
    }
    @Override public void updateScreen(){super.updateScreen();if(targetName!=null)targetName.updateCursorCounter();}
    @Override protected void drawGuiContainerBackgroundLayer(float partial,int mx,int my)
    {
        GL11.glColor4f(1,1,1,1);ClientUtils.bindTexture("immersiveengineering:textures/gui/turret_prototype.png");
        drawTexturedModalRect(guiLeft,guiTop,0,0,176,222);
        ClientUtils.drawGradientRect(guiLeft+8,guiTop+53,guiLeft+108,guiTop+57,0xff555555,0xff555555);
        if(tile.getGuiCharge()>0)ClientUtils.drawGradientRect(guiLeft+8,guiTop+53,guiLeft+8+20*tile.getGuiCharge(),guiTop+57,0xffedbf2d,0xffb67b16);
        else if(tile.getGuiCooldown()>0)ClientUtils.drawGradientRect(guiLeft+8,guiTop+53,guiLeft+8+20*tile.getGuiCooldown(),guiTop+57,0xff7777aa,0xff444477);
    }
    @Override protected void drawGuiContainerForegroundLayer(int x,int y)
    {
        fontRendererObj.drawString(tile.getGuiEnergy()+" / 16000 RF",98,132,0xffffff);
        fontRendererObj.drawString(StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype.targets"),8,62,0xffffff);
        ContainerGunTurretPrototype c=(ContainerGunTurretPrototype)inventorySlots;
        for(int i=0;i<8;i++){String name=c.getDisplayTargetName(page*8+i);if(!name.isEmpty())fontRendererObj.drawString(fontRendererObj.trimStringToWidth(name,77),8+(i%2)*80,98+(i/2)*8,0xffffff);}
    }
    @Override public void drawScreen(int x,int y,float partial)
    {
        if(power!=null){power.displayString=label(tile.isEnabled()?"powerOn":"powerOff");energy.displayString=tile.isExport()?"RF>":"RF<";
            range.displayString=Integer.toString(tile.getGuiRange());redstone.displayString=tile.isRedstoneInverted()?"RS-":"RS+";filter.displayString=label(tile.isWhitelist()?"filterAllow":"filterDeny");output.displayString=tile.isAutoOutput()?"O+":"O-";pageButton.displayString=(page+1)+"/2";animals.displayString=tile.isAttackAnimals()?"A+":"A-";animals.enabled=!tile.isEnabled();neutrals.displayString=tile.isAttackNeutrals()?"N+":"N-";neutrals.enabled=!tile.isEnabled();
            redstone.enabled=!tile.isEnabled();filter.enabled=!tile.isEnabled();addName.enabled=!tile.isEnabled();removeName.enabled=!tile.isEnabled();}
        super.drawScreen(x,y,partial);if(targetName!=null)targetName.drawTextBox();
        ArrayList<String> tip=new ArrayList<String>();
        if(y>=guiTop+6 && y<guiTop+24){int local=x-guiLeft;String key=local>=8&&local<43?"power":local>=46&&local<81?"energy":local>=84&&local<119?"range":local>=122&&local<157?"redstone":null;
            if(key!=null){tip.add(label(key));
                if(key.equals("power"))tip.add(label(tile.isEnabled()?"powerStateOn":"powerStateOff"));
                else if(key.equals("energy")){tip.add(label(tile.isExport()?"energyStateOut":"energyStateIn"));tip.add(tile.getGuiEnergy()+" / 16000 RF");}
                else if(key.equals("redstone")){tip.add(label(tile.isRedstoneInverted()?"redstoneStateOff":"redstoneStateOn"));if(tile.isEnabled())tip.add(label("redstoneLocked"));}}}
        if(y>=guiTop+57 && y<guiTop+75 && x>=guiLeft+88 && x<guiLeft+118)tip.add(StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype.page"));
        if(y>=guiTop+78 && y<guiTop+96 && x>=guiLeft+8 && x<guiLeft+167)tip.add(StatCollector.translateToLocal("gui.ImmersiveEngineering.gunTurretPrototype.nameHelp"));
        if(y>=guiTop+98 && y<guiTop+130 && x>=guiLeft+8 && x<guiLeft+168)
        {
            int index=page*8+(y-guiTop-98)/8*2+(x-guiLeft-8)/80;
            String name=((ContainerGunTurretPrototype)inventorySlots).getDisplayTargetName(index);
            if(!name.isEmpty()){tip.add(name);tip.add(label("select"));}
        }
        if(y>=guiTop+35 && y<guiTop+51)
        {
            if(x>=guiLeft+44 && x<guiLeft+60 && tile.getStackInSlot(0)==null)tip.add(label("ammoSlot"));
            if(x>=guiLeft+80 && x<guiLeft+96 && tile.getStackInSlot(1)==null)tip.add(label("casingSlot"));
        }
        if(y>=guiTop+57 && y<guiTop+75 && x>=guiLeft+122 && x<guiLeft+167){tip.add(label("filter"));tip.add(label(tile.isWhitelist()?"filterStateAllow":"filterStateDeny"));if(tile.isEnabled())tip.add(label("filterLocked"));}
        if(y>=guiTop+31 && y<guiTop+49 && x>=guiLeft+122 && x<guiLeft+143){tip.add(label("animals"));tip.add(label(tile.isAttackAnimals()?"animalsOn":"animalsOff"));if(tile.isEnabled())tip.add(label("filterLocked"));}
        if(y>=guiTop+31 && y<guiTop+49 && x>=guiLeft+146 && x<guiLeft+167){tip.add(label("neutrals"));tip.add(label(tile.isAttackNeutrals()?"neutralsOn":"neutralsOff"));if(tile.isEnabled())tip.add(label("filterLocked"));}
        if(y>=guiTop+31 && y<guiTop+49 && x>=guiLeft+8 && x<guiLeft+38){tip.add(label("output"));tip.add(label(tile.isAutoOutput()?"outputStateOn":"outputStateOff"));}
        if(y>=guiTop+53 && y<guiTop+57 && x>=guiLeft+8 && x<guiLeft+108)
        {
            tip.add(label("charge"));
            if(tile.getGuiCharge()>0)tip.add(label("chargingProgress")+": "+tile.getGuiCharge()+" / 5");
            else if(tile.getGuiCooldown()>0)tip.add(label("cooldownProgress")+": "+tile.getGuiCooldown()+" / 5");
            else tip.add(label("chargeIdle"));
        }
        if(!tip.isEmpty())ClientUtils.drawHoveringText(tip,x,y,fontRendererObj,guiLeft+xSize,-1);
    }
}
