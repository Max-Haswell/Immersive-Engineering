import blusunrize.immersiveengineering.api.crafting.BlueprintCraftingRecipe;
import blusunrize.immersiveengineering.common.IEContent;
import blusunrize.immersiveengineering.common.items.ItemEngineersBlueprint;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchRecipeSelection;
import blusunrize.immersiveengineering.common.blocks.metal.AutoWorkbenchProcess.Result;
import cofh.api.energy.IEnergyStorage;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class AutoWorkbenchRecipeSelectionTest {
    static class Energy implements IEnergyStorage {
        int value=1000;
        public int extractEnergy(int n, boolean s) { int v=Math.min(value,n); if(!s)value-=v; return v; }
        public int receiveEnergy(int n, boolean s) { return 0; }
        public int getEnergyStored() { return value; }
        public int getMaxEnergyStored() { return 1000; }
    }
    static void check(boolean v) { if(!v)throw new AssertionError(); }
    public static void main(String[] args) {
        IEContent.itemBlueprint=new ItemEngineersBlueprint(); ItemStack bp=new ItemStack(IEContent.itemBlueprint);
        Item input=new Item(), out=new Item(); ItemStack[] inputs={new ItemStack(input)}, output={null}; Energy energy=new Energy();
        BlueprintCraftingRecipe recipe=new BlueprintCraftingRecipe(); recipe.inputs=new Object[]{new ItemStack(input)}; recipe.output=new ItemStack(out);
        BlueprintCraftingRecipe.recipes=new BlueprintCraftingRecipe[]{recipe}; AutoWorkbenchProcess process=new AutoWorkbenchProcess();
        check(AutoWorkbenchRecipeSelection.tick(process,bp,0,inputs,output,energy,true)==Result.PROGRESSED);
        check(AutoWorkbenchRecipeSelection.tick(process,new ItemStack(new Item()),0,inputs,output,energy,true)==Result.RESET);
        check(AutoWorkbenchRecipeSelection.tick(process,bp,1,inputs,output,energy,true)==Result.IDLE);
        bp.damage=-1; check(AutoWorkbenchRecipeSelection.tick(process,bp,0,inputs,output,energy,true)==Result.IDLE);
        bp.damage=1; check(AutoWorkbenchRecipeSelection.tick(process,bp,0,inputs,output,energy,true)==Result.IDLE);
        bp.damage=0; bp.stackSize=2; check(AutoWorkbenchRecipeSelection.tick(process,bp,0,inputs,output,energy,true)==Result.IDLE);
        bp.stackSize=1; check(AutoWorkbenchRecipeSelection.tick(process,bp,0,inputs,output,energy,false)==Result.PAUSED);
        check(inputs[0].stackSize==1 && output[0]==null && energy.value==872);
    }
}
