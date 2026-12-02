package techguns.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import techguns.TGRecipeSerializers;
import techguns.items.blueprint.BlueprintKnowledge;

/**
 * A shaped crafting recipe that only works for a player who has studied the named blueprint.
 * The crafting result is decided on the server, so an unknowing player simply gets no result.
 * Crafting without a player behind it (automatic crafters) is not limited.
 */
public final class BlueprintShapedRecipe extends ShapedRecipe {
    public final String blueprint;
    public BlueprintShapedRecipe(ShapedRecipe base, String blueprint) {
        super(base.getGroup(), base.category(), base.pattern, base.getResultItem(RegistryAccess.EMPTY), base.showNotification());
        this.blueprint = blueprint;
    }
    @Override public boolean matches(CraftingInput container, Level level) {
        if (!super.matches(container, level)) return false;
        if (level.isClientSide) return true;
        Player player = crafter(container, level);
        return player == null || player.getAbilities().instabuild || BlueprintKnowledge.knows(level, player.getUUID(), blueprint);
    }
    @Override public RecipeSerializer<?> getSerializer() { return TGRecipeSerializers.BLUEPRINT_SHAPED.get(); }

    private static Player crafter(CraftingInput input, Level level) {
        Player current = net.neoforged.neoforge.common.CommonHooks.getCraftingPlayer();
        if (current != null) return current;
        // CraftingInput trims empty margins, but retains the exact stack instances in the grid.
        var first = input.items().stream().filter(stack -> !stack.isEmpty()).findFirst().orElse(null);
        if (first == null) return null;
        for (var player : level.players()) {
            for (var slot : player.containerMenu.slots) {
                if (slot.container instanceof CraftingContainer && slot.getItem() == first) return player;
            }
        }
        return null;
    }

    public static final class Serializer implements RecipeSerializer<BlueprintShapedRecipe> {
        private final ShapedRecipe.Serializer shaped = new ShapedRecipe.Serializer();
        private final MapCodec<BlueprintShapedRecipe> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                shaped.codec().forGetter((BlueprintShapedRecipe r) -> r),
                Codec.STRING.fieldOf("blueprint").forGetter(r -> r.blueprint)
        ).apply(instance, BlueprintShapedRecipe::new));
        private final StreamCodec<RegistryFriendlyByteBuf, BlueprintShapedRecipe> stream = StreamCodec.composite(
                shaped.streamCodec(), r -> r, ByteBufCodecs.STRING_UTF8, r -> r.blueprint, BlueprintShapedRecipe::new);
        @Override public MapCodec<BlueprintShapedRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf,BlueprintShapedRecipe> streamCodec() { return stream; }
    }
}
