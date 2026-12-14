package blusunrize.immersiveengineering.common.util.compat;

import java.lang.reflect.Field;

import blusunrize.immersiveengineering.api.crafting.GardenClocheRecipe;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import blusunrize.immersiveengineering.common.Config;
import cpw.mods.fml.common.Loader;

public class EtFuturumHelper extends IECompatModule
{
	static Class c_EntityLingeringEffect;
	public static void createLingeringPotionEffect(World world, double x, double y, double z, ItemStack potion, EntityLivingBase thrower)
	{
		if(!Loader.isModLoaded("etfuturum"))
			return;
		try{
			if(c_EntityLingeringEffect==null)
				c_EntityLingeringEffect = Class.forName("ganymedes01.etfuturum.entities.EntityLingeringEffect");
			if(c_EntityLingeringEffect!=null)
			{
				Entity ent = (Entity)c_EntityLingeringEffect.getConstructor(World.class).newInstance(world);
				Field f = c_EntityLingeringEffect.getDeclaredField("thrower");
				f.setAccessible(true);
				f.set(ent, thrower);
				
				f = c_EntityLingeringEffect.getDeclaredField("stack");
				f.setAccessible(true);
				f.set(ent, potion);
				
				ent.setPosition(x, y, z);
				world.spawnEntityInWorld(ent);
			}
		}catch(Exception e){
		}

	}
	
	@Override
	public void preInit()
	{
	}
	@Override
	public void init()
	{
		Config.setBoolean("etfuturumBullets", true);
		try{
			c_EntityLingeringEffect = Class.forName("ganymedes01.etfuturum.entities.EntityLingeringEffect");
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	@Override
	public void postInit()
	{
		EtFuturumThermoelectric.register();
		GardenClocheEtFuturum.register();
		EtFuturumSpongeRecipe.register();
		OptionalSqueezerRecipes.registerBeetroot();
		GardenClocheEtFuturum.registerExtras();
		Block chorusFlower = GameRegistry.findBlock("etfuturum", "chorus_flower");
		Block chorusStem = GameRegistry.findBlock("etfuturum", "chorus_plant");
		ItemStack chorusFruit = GameRegistry.findItemStack("etfuturum", "chorus_fruit", 1);
		if (chorusFlower != null && net.minecraft.item.Item.getItemFromBlock(chorusFlower) != null)
			blusunrize.immersiveengineering.common.blocks.metal.GardenClocheVanillaRecipes.registerChorus(
				new ItemStack(chorusFlower), new ItemStack(Blocks.end_stone), chorusFruit, chorusStem, chorusFlower);
		// EFR registers these only when beetroot is enabled. Older Et Futurum
		// variants lacking any component simply skip this optional recipe.
		ItemStack seed = GameRegistry.findItemStack("etfuturum", "beetroot_seeds", 1);
		ItemStack beetroot = GameRegistry.findItemStack("etfuturum", "beetroot", 2);
		Block crop = GameRegistry.findBlock("etfuturum", "beetroots");
		if (seed != null && seed.getItem() != null && beetroot != null && beetroot.getItem() != null && crop != null)
			GardenClocheRecipe.register(seed, new ItemStack(Blocks.dirt), new ItemStack[]{beetroot, seed}, crop, 7);
	}
}
