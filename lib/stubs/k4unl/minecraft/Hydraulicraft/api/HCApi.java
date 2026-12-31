package k4unl.minecraft.Hydraulicraft.api;

/**
 * Compile-time stub of HydrauliCraft's HCApi.
 * Only the members used by the mod's HydCraftHelper are modelled.
 */
public class HCApi
{
    private static final HCApi INSTANCE = new HCApi();

    public static HCApi getInstance()
    {
        return INSTANCE;
    }

    public TrolleyRegistrar getTrolleyRegistrar()
    {
        return null;
    }

    public RecipeHandler getRecipeHandler()
    {
        return null;
    }

    public static class TrolleyRegistrar
    {
        public void registerTrolley(IHarvesterTrolley trolley)
        {
        }

        public net.minecraft.item.ItemStack getTrolleyItem(String id)
        {
            return null;
        }
    }

    public static class RecipeHandler
    {
        public void addAssemblerRecipe(Object recipe)
        {
        }
    }
}
