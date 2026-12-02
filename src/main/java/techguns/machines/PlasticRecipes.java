package techguns.machines;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.core.registries.BuiltInRegistries;
public final class PlasticRecipes {
    public static boolean register(List<ChemicalRecipe> recipes, ChemicalRecipe original) {
        if (!BuiltInRegistries.FLUID.containsKey(ResourceLocation.fromNamespaceAndPath("thermal", "crude_oil"))) {
            recipes.add(original);
        }
        for (String id : List.of("techguns:oil", "thermal:tree_oil", "thermal:crude_oil")) {
            ResourceLocation key = ResourceLocation.parse(id);
            if (!BuiltInRegistries.FLUID.containsKey(key)) continue;
            Fluid fluid = BuiltInRegistries.FLUID.get(key);
            Ingredient[] inputs = { original.inputs()[0], Ingredient.EMPTY, Ingredient.EMPTY };
            recipes.add(new ChemicalRecipe(inputs, new int[]{1,0,0}, new FluidStack(fluid,500),
                    original.fluidOutput(),original.output().copy(),original.swap(),original.power()));
        }
        return true;
    }
}

