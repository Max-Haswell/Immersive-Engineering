package minetweaker.api.item;
public class IngredientStack implements IIngredient {
 private final IIngredient ingredient; private final int amount;
 public IngredientStack(IIngredient ingredient,int amount){this.ingredient=ingredient;this.amount=amount;}
 public int getAmount(){return amount;}
}
