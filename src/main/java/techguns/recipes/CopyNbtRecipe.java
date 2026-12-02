package techguns.recipes;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import techguns.TGRecipeSerializers;
import techguns.items.guns.GenericGun;

/** Original ShapedOreRecipeCopyNBTFactory: copy the last gun's whole tag, without reloading it. */
public final class CopyNbtRecipe extends ShapedRecipe {
    private CopyNbtRecipe(ShapedRecipe recipe) {
        super(recipe.getId(),recipe.getGroup(),recipe.getWidth(),recipe.getHeight(),recipe.getIngredients(),recipe.getResultItem());
    }
    @Override public RecipeSerializer<?> getSerializer() { return TGRecipeSerializers.COPY_NBT.get(); }
    @Override public ItemStack assemble(CraftingContainer input) {
        int source=0;
        for(int i=0;i<input.getContainerSize();i++) if(input.getItem(i).getItem() instanceof GenericGun||input.getItem(i).getItem() instanceof techguns.items.armors.TGSuitArmor) source=i;
        var result=super.assemble(input);
        var from=input.getItem(source);
        if(from.hasTag()) result.setTag(from.getTag().copy());
        if(from.getItem() instanceof techguns.items.armors.TGSuitArmor){
            result.removeTagKey("Damage");
            if(from.isDamaged()&&from.getMaxDamage()>0&&result.isDamageableItem())
                result.setDamageValue(Math.min(result.getMaxDamage()-1,Math.round((float)from.getDamageValue()/from.getMaxDamage()*result.getMaxDamage())));
        }
        return result;
    }
    public static final class Serializer implements RecipeSerializer<CopyNbtRecipe> {
        private final ShapedRecipe.Serializer delegate=new ShapedRecipe.Serializer();
        @Override public CopyNbtRecipe fromJson(ResourceLocation id,JsonObject json) { return new CopyNbtRecipe(delegate.fromJson(id,json)); }
        @Override public CopyNbtRecipe fromNetwork(ResourceLocation id,FriendlyByteBuf buffer) { return new CopyNbtRecipe(delegate.fromNetwork(id,buffer)); }
        @Override public void toNetwork(FriendlyByteBuf buffer,CopyNbtRecipe recipe) { delegate.toNetwork(buffer,recipe); }
    }
}
