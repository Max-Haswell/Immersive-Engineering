package blusunrize.immersiveengineering.common.util.compat;

import ic2.api.energy.event.EnergyTileLoadEvent;
import ic2.api.energy.event.EnergyTileUnloadEvent;
import ic2.api.energy.tile.IEnergySink;
import ic2.api.energy.tile.IEnergyTile;
import ic2.api.item.ElectricItem;
import ic2.api.item.IElectricItem;
import ic2.api.item.IC2Items;
import blusunrize.immersiveengineering.api.crafting.GardenClocheFertilizer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import blusunrize.immersiveengineering.api.tool.ChemthrowerHandler;

public class IC2Helper extends IECompatModule
{
	public static void loadIC2Tile(TileEntity tile)
	{
		MinecraftForge.EVENT_BUS.post(new EnergyTileLoadEvent((IEnergyTile)tile));
	}
	public static void unloadIC2Tile(TileEntity tile)
	{
		MinecraftForge.EVENT_BUS.post(new EnergyTileUnloadEvent((IEnergyTile)tile));
	}

	public static boolean isEnergySink(TileEntity sink)
	{
		return sink instanceof IEnergySink;
	}
	public static boolean isAcceptingEnergySink(TileEntity sink, TileEntity tile, ForgeDirection fd)
	{
		return sink instanceof IEnergySink && ((IEnergySink)sink).acceptsEnergyFrom(tile, fd);
	}

	public static double acceptedEnergy(final TileEntity sink, final ForgeDirection fd, double amount, double voltage, boolean simulate)
	{
		if (!(sink instanceof IEnergySink)) return 0;
		return IC2EnergyTransfer.accepted(new IC2EnergyTransfer.Sink() {
			public double demand() { return ((IEnergySink)sink).getDemandedEnergy(); }
			public double inject(double offered, double packetVoltage) { return ((IEnergySink)sink).injectEnergy(fd, offered, packetVoltage); }
		}, amount, voltage, simulate);
	}
	
	public static boolean isElectricItem(ItemStack stack)
	{
		return stack!=null && stack.getItem() instanceof IElectricItem;
	}
	public static double getCurrentItemCharge(ItemStack stack)
	{
		if(stack!=null && stack.getItem() instanceof IElectricItem)
			return ElectricItem.manager.getCharge(stack);
		return 0;
	}
	public static double getMaxItemCharge(ItemStack stack)
	{
		if(stack!=null && stack.getItem() instanceof IElectricItem)
			return ((IElectricItem)stack.getItem()).getMaxCharge(stack);
		return 0;
	}
	public static double dischargeItem(ItemStack stack, double amount)
	{
		if(stack!=null && stack.getItem() instanceof IElectricItem)
			return ElectricItem.manager.discharge(stack, amount, 5, true, false, false);
		return 0;
	}
	public static double chargeItem(ItemStack stack, double amount, boolean simulate)
	{
		if(stack!=null && stack.getItem() instanceof IElectricItem)
			return ElectricItem.manager.charge(stack, amount, 5, false, simulate);
		return 0;
	}
	@Override
	public void preInit()
	{
	}
	@Override
	public void init()
	{
		ChemthrowerHandler.registerFlammable("ic2biogas");
	}
	@Override
	public void postInit() 
	{
		ItemStack fertilizer = IC2Items.getItem("fertilizer");
		if (fertilizer != null && fertilizer.getItem() != null && fertilizer.stackSize > 0)
			GardenClocheFertilizer.registerExactIfAbsent(fertilizer, 1.25f);
	}
}
