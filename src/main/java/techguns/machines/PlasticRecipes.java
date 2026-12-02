package techguns.machines;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
public final class PlasticRecipes {
    public static boolean register(List<ChemicalRecipe> recipes, ChemicalRecipe original) {
        if (!ForgeRegistries.FLUIDS.containsKey(new ResourceLocation("thermal", "crude_oil"))) {
            recipes.add(original);
        }
        for (String id : List.of("techguns:oil", "thermal:tree_oil", "thermal:crude_oil")) {
            ResourceLocation key = new ResourceLocation(id);
            if (!ForgeRegistries.FLUIDS.containsKey(key)) continue;
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(key);
            Ingredient[] inputs = { original.inputs()[0], Ingredient.EMPTY, Ingredient.EMPTY };
            recipes.add(new ChemicalRecipe(inputs, new int[]{1,0,0}, new FluidStack(fluid,500),
                    original.fluidOutput(),original.output().copy(),original.swap(),original.power()));
        }
        return true;
    }
}

