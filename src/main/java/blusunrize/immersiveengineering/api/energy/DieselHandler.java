package blusunrize.immersiveengineering.api.energy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import blusunrize.immersiveengineering.api.ApiUtils;
import blusunrize.immersiveengineering.common.IEContent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * @author BluSunrize - 23.04.2015
 *
 * The Fuel Handler for the Diesel Generator. Use this to register custom fuels
 */
public class DieselHandler
{
	static HashMap<String, Integer> dieselGenBurnTime = new HashMap<String, Integer>();
	static Set<Fluid> drillFuel = new HashSet<Fluid>();
	/**
	 * @param fuel the fluid to be used as fuel
	 * @param time the total burn time gained from 1000 mB
	 */
	public static void registerFuel(Fluid fuel, int time)
	{
		if(fuel!=null)
			dieselGenBurnTime.put(fuel.getName(), time);
	}
	public static int getBurnTime(Fluid fuel)
	{
		Integer time = fuel==null ? null : dieselGenBurnTime.get(fuel.getName());
		return time==null ? 0 : time;
	}
	public static boolean isValidFuel(Fluid fuel)
	{
		if(fuel!=null)
			return dieselGenBurnTime.containsKey(fuel.getName());
		return false;
	}
	public static HashMap<String, Integer> getFuelValues()
	{
		return dieselGenBurnTime;
	}
	public static Map<String, Integer> getFuelValuesSorted(boolean inverse)
	{
		return ApiUtils.sortMap(dieselGenBurnTime, inverse);
	}

	public static void registerDrillFuel(Fluid fuel)
	{
		if(fuel!=null)
			drillFuel.add(fuel);
	}
	public static boolean isValidDrillFuel(Fluid fuel)
	{
		return fuel!=null && drillFuel.contains(fuel);
	}

	/** A recipe must never divide by zero, consume nothing, or produce invalid outputs. */
	public static boolean validProcessingRecipe(Object input, int time, FluidStack fluid, ItemStack output)
	{
		if(time<=0 || (fluid==null && output==null))return false;
		if(output!=null && (output.getItem()==null || output.stackSize<=0 || output.stackSize>Math.min(64,output.getMaxStackSize())))return false;
		if(fluid!=null && (fluid.getFluid()==null || fluid.amount<=0))return false;
		if(input instanceof ItemStack)
		{
			ItemStack stack=(ItemStack)input;
			return stack.getItem()!=null && stack.stackSize>0;
		}
		if(input instanceof List)
			for(Object candidate:(List<?>)input)
				if(candidate instanceof ItemStack && ((ItemStack)candidate).getItem()!=null && ((ItemStack)candidate).stackSize>0)return true;
		return false;
	}

	/** Output compatibility includes NBT, exact metadata, and both item and tank capacity. */
	public static boolean canFitProcessingOutputs(ItemStack existing,ItemStack output,FluidStack stored,FluidStack fluid,int capacity)
	{
		if(capacity<0)return false;
		if(output!=null && maxProcessingBatch(existing,output,1)==0)return false;
		if(fluid!=null)
		{
			if(fluid.getFluid()==null || fluid.amount<=0 || (stored!=null && (stored.getFluid()==null || stored.amount<0 || !stored.isFluidEqual(fluid))))return false;
			if((long)(stored==null?0:stored.amount)+fluid.amount>capacity)return false;
		}
		return true;
	}

	/** Largest safe batch, checking the final stack rather than only the original item limit. */
	public static int maxProcessingBatch(ItemStack existing,ItemStack output,int requested)
	{
		if(requested<=0)return 0;
		requested=Math.min(9,requested);
		if(output==null)return requested;
		if(output.getItem()==null || output.stackSize<=0)return 0;
		if(existing!=null && (existing.getItem()==null || existing.stackSize<=0 || existing.getItem()!=output.getItem()
				|| existing.getItemDamage()!=output.getItemDamage() || !ItemStack.areItemStackTagsEqual(existing,output)))return 0;
		for(int n=requested;n>0;n--)
		{
			long size=(long)(existing==null?0:existing.stackSize)+(long)output.stackSize*n;
			if(size>64)continue;
			ItemStack result=(existing==null?output:existing).copy();
			result.stackSize=(int)size;
			if(size<=result.getMaxStackSize())return n;
		}
		return 0;
	}

	public static class SqueezerRecipe
	{
		public final Object input;
		public final ItemStack output;
		public final int time;
		public final FluidStack fluid;
		public SqueezerRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
		{
			this.input = ApiUtils.convertToValidRecipeInput(input);
			this.output=itemOutput;
			this.time=time;
			this.fluid=fluid;
		}
	}
	public static ArrayList<SqueezerRecipe> squeezerList = new ArrayList<SqueezerRecipe>();
	public static void addSqueezerRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
	{
		if(input instanceof String && !OreDictionary.doesOreNameExist((String)input))
			return;
		squeezerList.add(new SqueezerRecipe(input, time, fluid, itemOutput));
	}
	public static SqueezerRecipe findSqueezerRecipe(ItemStack input)
	{
		if(input==null || input.getItem()==null || input.stackSize<=0)return null;
		for(SqueezerRecipe recipe : squeezerList)
			if(recipe!=null && validProcessingRecipe(recipe.input,recipe.time,recipe.fluid,recipe.output) && ApiUtils.stackMatchesObject(input, recipe.input))
				return recipe;
		return null;
	}
	public static List<SqueezerRecipe> removeSqueezerRecipes(ItemStack stack)
	{
		List<SqueezerRecipe> list = new ArrayList();
		Iterator<SqueezerRecipe> it = squeezerList.iterator();
		while(it.hasNext())
		{
			SqueezerRecipe ir = it.next();
			if(ir!=null && ir.output!=null && stack!=null && OreDictionary.itemMatches(ir.output, stack, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}
	public static Map<String, Integer> getPlantoilValuesSorted(boolean inverse)
	{
		HashMap<String, Integer> map = new HashMap<String, Integer>();
		for(SqueezerRecipe recipe : squeezerList)
			if(recipe!=null && recipe.fluid!=null && recipe.fluid.getFluid()==IEContent.fluidPlantoil)
			{
				ItemStack is = displayInput(recipe.input);
				if(is!=null) map.put(is.getDisplayName(), recipe.fluid.amount);
			}
		return ApiUtils.sortMap(map, inverse);
	}

	public static class FermenterRecipe
	{
		public final Object input;
		public final ItemStack output;
		public final int time;
		public final FluidStack fluid;
		public FermenterRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
		{
			this.input = ApiUtils.convertToValidRecipeInput(input);
			this.output=itemOutput;
			this.time=time;
			this.fluid=fluid;
		}
	}
	public static ArrayList<FermenterRecipe> fermenterList = new ArrayList<FermenterRecipe>();
	public static void addFermenterRecipe(Object input, int time, FluidStack fluid, ItemStack itemOutput)
	{
		if(input instanceof String && !OreDictionary.doesOreNameExist((String)input))
			return;
		fermenterList.add(new FermenterRecipe(input, time, fluid, itemOutput));
	}
	public static FermenterRecipe findFermenterRecipe(ItemStack input)
	{
		if(input==null || input.getItem()==null || input.stackSize<=0)return null;
		for(FermenterRecipe recipe : fermenterList)
			if(recipe!=null && validProcessingRecipe(recipe.input,recipe.time,recipe.fluid,recipe.output) && ApiUtils.stackMatchesObject(input, recipe.input))
				return recipe;
		return null;
	}
	public static List<FermenterRecipe> removeFermenterRecipes(ItemStack stack)
	{
		List<FermenterRecipe> list = new ArrayList();
		Iterator<FermenterRecipe> it = fermenterList.iterator();
		while(it.hasNext())
		{
			FermenterRecipe ir = it.next();
			if(ir!=null && ir.output!=null && stack!=null && OreDictionary.itemMatches(ir.output, stack, true))
			{
				list.add(ir);
				it.remove();
			}
		}
		return list;
	}
	public static Map<String, Integer> getEthanolValuesSorted(boolean inverse)
	{
		HashMap<String, Integer> map = new HashMap<String, Integer>();
		for(FermenterRecipe recipe : fermenterList)
			if(recipe!=null && recipe.fluid!=null && recipe.fluid.getFluid()==IEContent.fluidEthanol)
			{
				ItemStack is = displayInput(recipe.input);
				if(is!=null) map.put(is.getDisplayName(), recipe.fluid.amount);
			}
		return ApiUtils.sortMap(map, inverse);
	}
	/** Pick a valid representative for the manual; optional ore lists can be empty. */
	private static ItemStack displayInput(Object input)
	{
		if(input instanceof ItemStack)
		{
			ItemStack stack=(ItemStack)input;
			return stack.getItem()!=null && stack.stackSize>0?stack:null;
		}
		if(input instanceof List)
			for(Object candidate:(List)input)
				if(candidate instanceof ItemStack)
				{
					ItemStack stack=(ItemStack)candidate;
					if(stack.getItem()!=null && stack.stackSize>0)return stack;
				}
		return null;
	}
	//	static HashMap<String, Integer> ethanolOutput = new HashMap<String, Integer>();
	//	/**
	//	 * @param input either itemstack or OreDictionary name
	//	 * @param output the output of ethanol in mB per item
	//	 */
	//	public static void registerEthanolSource(Object input, int output)
	//	{
	//		if(input instanceof String)
	//			ethanolOutput.put((String)input, output);
	//		else 
	//		{
	//			if(input instanceof Item)
	//				input = new ItemStack((Item)input);
	//			if(input instanceof Block)
	//				input = new ItemStack((Block)input);
	//			if(input instanceof ItemStack && !ApiUtils.nameFromStack((ItemStack)input).isEmpty())
	//				ethanolOutput.put(ApiUtils.nameFromStack((ItemStack)input)+"::"+((ItemStack)input).getItemDamage(), output);
	//		}
	//	}
	//	public static int getEthanolOutput(ItemStack stack)
	//	{
	//		for(Map.Entry<String,Integer> e : ethanolOutput.entrySet())
	//			if(ApiUtils.compareToOreName(stack, e.getKey()))
	//				return e.getValue();
	//			else
	//			{
	//				int lIndx = e.getKey().lastIndexOf("::");
	//				if(lIndx>0)
	//				{
	//					String key = e.getKey().substring(0,lIndx);
	//					try{
	//						int reqMeta = Integer.parseInt(e.getKey().substring(lIndx+2));
	//						if(key.equals(ApiUtils.nameFromStack(stack)) && (reqMeta==OreDictionary.WILDCARD_VALUE || reqMeta==stack.getItemDamage()))
	//							return e.getValue();
	//					}catch(Exception exception){}
	//				}
	//			}
	//		return 0;
	//	}
	//	public static HashMap<String, Integer> getEthanolValues()
	//	{
	//		return ethanolOutput;
	//	}
	//	public static Map<String, Integer> getEthanolValuesSorted(boolean inverse)
	//	{
	//		return ApiUtils.sortMap(ethanolOutput, inverse);
	//	}

	public static class RefineryRecipe
	{
		public final FluidStack input0;
		public final FluidStack input1;
		public final FluidStack output;
		public RefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output)
		{
			this.input0 = input0;
			this.input1 = input1;
			this.output = output;
		}
	}
	public static ArrayList<RefineryRecipe> refineryList = new ArrayList<RefineryRecipe>();
	public static void addRefineryRecipe(FluidStack input0, FluidStack input1, FluidStack output)
	{
		refineryList.add(new RefineryRecipe(input0, input1, output));
	}
	/** A machine cannot safely process an incomplete or non-positive public recipe entry. */
	public static boolean isUsableRefineryRecipe(RefineryRecipe recipe)
	{
		return recipe!=null && usableFluid(recipe.input0) && usableFluid(recipe.input1) && usableFluid(recipe.output);
	}
	private static boolean usableFluid(FluidStack fluid)
	{return fluid!=null && fluid.amount>0 && fluid.getFluid()!=null;}
	public static RefineryRecipe findIncompleteRefineryRecipe(FluidStack input0, FluidStack input1)
	{
		if(input0==null && input1==null)
			return null;
		for(RefineryRecipe recipe : refineryList)
		{
			if(!isUsableRefineryRecipe(recipe))continue;
			if(input0!=null && input1==null)
			{
				if(input0.isFluidEqual(recipe.input0) || input0.isFluidEqual(recipe.input1))
					return recipe;
			}
			else if(input0==null && input1!=null)
			{
				if(input1.isFluidEqual(recipe.input0) || input1.isFluidEqual(recipe.input1))
					return recipe;
			}
			else if( (input0.isFluidEqual(recipe.input0)&&input1.isFluidEqual(recipe.input1)) || (input0.isFluidEqual(recipe.input1)&&input1.isFluidEqual(recipe.input0)) )
				return recipe;
		}
		return null;
	}
	public static RefineryRecipe findRefineryRecipe(FluidStack input0, FluidStack input1)
	{
		if(input0==null || input1==null)
			return null;
		for(RefineryRecipe recipe : refineryList)
		{
			if(!isUsableRefineryRecipe(recipe))continue;
			if( (input0.isFluidEqual(recipe.input0)&&input1.isFluidEqual(recipe.input1)) || (input0.isFluidEqual(recipe.input1)&&input1.isFluidEqual(recipe.input0)) )
				return recipe;
		}
		return null;
	}
	//	public static List<RefineryRecipe> removeFermenterRecipes(ItemStack stack)
	//	{
	//		List<RefineryRecipe> list = new ArrayList();
	//		Iterator<RefineryRecipe> it = fermenterList.iterator();
	//		while(it.hasNext())
	//		{
	//			RefineryRecipe ir = it.next();
	//			if(ir!=null && ir.output!=null && stack!=null && OreDictionary.itemMatches(ir.output, stack, true))
	//			{
	//				list.add(ir);
	//				it.remove();
	//			}
	//		}
	//		return list;
	//	}
}