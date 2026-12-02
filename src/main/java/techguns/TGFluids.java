package techguns;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.registries.*;
/** Fluids used in recipes; no generation, deposits or NPC systems. */
public final class TGFluids {
    public static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES,Techguns.MODID);
    public static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(Registries.FLUID,Techguns.MODID);
    public static final DeferredHolder<FluidType, FluidType> ACID_TYPE=TYPES.register("creeper_acid",()->new FluidType(FluidType.Properties.create().density(100).viscosity(1000).descriptionId("techguns.fluid.creeperacid")){
        @Override public void initializeClient(java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions> consumer){consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions(){public ResourceLocation getStillTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/acid_still");}public ResourceLocation getFlowingTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/acid_flow");}});}
    });
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> ACID=FLUIDS.register("creeper_acid",()->new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> ACID_FLOWING=FLUIDS.register("flowing_creeper_acid",()->new BaseFlowingFluid.Flowing(properties()));
    public static final DeferredHolder<Block, LiquidBlock> ACID_BLOCK=TGWeaponBlocks.BLOCKS.register("block_creeper_acid",()->new LiquidBlock(ACID.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)){
        @Override public void entityInside(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.Level level,net.minecraft.core.BlockPos pos,net.minecraft.world.entity.Entity entity){super.entityInside(state,level,pos,entity);if(!level.isClientSide&&entity instanceof net.minecraft.world.entity.LivingEntity living){var source=new techguns.damagesystem.TGDamageSource(level,"tg_poison",null,null,techguns.api.damagesystem.DamageType.POISON,techguns.deatheffects.EntityDeathUtils.DeathType.BIO);source.goreChance=1;source.knockbackMultiplier=0;living.hurt(source,2);}}
    });
    public static final DeferredHolder<Item, Item> ACID_BUCKET=TGItems.ITEMS.register("creeper_acid_bucket",()->new BucketItem(ACID.get(),new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    /**
     * Crude oil (added at the user's request; the original only used oil fluids of other mods). Its source is named "oil",
     * so the default FluidListOilWorldspawn ("oil", "crude_oil") finds it: desert oil clusters spawn with oil pools and
     * ore drills pump it from oil clusters. Has its own dark, glossy animated textures (also shown in the bucket).
     */
    public static final DeferredHolder<FluidType, FluidType> OIL_TYPE=TYPES.register("oil",()->new FluidType(FluidType.Properties.create().density(900).viscosity(6000).motionScale(.007).canExtinguish(false).supportsBoating(true).fallDistanceModifier(0f).descriptionId("block.techguns.oil")
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL,net.minecraft.sounds.SoundEvents.BUCKET_FILL).sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY,net.minecraft.sounds.SoundEvents.BUCKET_EMPTY)){
        @Override public void initializeClient(java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions> consumer){consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions(){
            public ResourceLocation getStillTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/oil_still");}
            public ResourceLocation getFlowingTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/oil_flow");}
            public ResourceLocation getOverlayTexture(){return ResourceLocation.withDefaultNamespace("block/water_overlay");}
            public int getTintColor(){return 0xFFFFFFFF;}
            public org.joml.Vector3f modifyFogColor(net.minecraft.client.Camera camera,float partialTick,net.minecraft.client.multiplayer.ClientLevel level,int renderDistance,float darkenWorldAmount,org.joml.Vector3f fluidFogColor){return new org.joml.Vector3f(.06f,.05f,.04f);}
            public void modifyFogRender(net.minecraft.client.Camera camera,net.minecraft.client.renderer.FogRenderer.FogMode mode,float renderDistance,float partialTick,float nearDistance,float farDistance,com.mojang.blaze3d.shaders.FogShape shape){com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(0f);com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(3f);}
        });}
    });
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> OIL=FLUIDS.register("oil",()->new BaseFlowingFluid.Source(oilProperties()));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> OIL_FLOWING=FLUIDS.register("flowing_oil",()->new BaseFlowingFluid.Flowing(oilProperties()));
    public static final DeferredHolder<net.minecraft.world.level.block.Block, LiquidBlock> OIL_BLOCK=TGWeaponBlocks.BLOCKS.register("oil",()->new LiquidBlock(OIL.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_BLACK)));
    /** Burns in furnaces and the fuel generator (lava bucket: 20000 ticks). */
    public static final DeferredHolder<net.minecraft.world.item.Item, Item> OIL_BUCKET=TGItems.ITEMS.register("oil_bucket",()->new BucketItem(OIL.get(),new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)){
        @Override public int getBurnTime(ItemStack stack,@org.jetbrains.annotations.Nullable net.minecraft.world.item.crafting.RecipeType<?> type){return 16000;}
    });
    /** Steam from the chemical laboratory; only kept in tanks, it has no block and no bucket. */
    public static final DeferredHolder<net.neoforged.neoforge.fluids.FluidType, FluidType> STEAM_TYPE=TYPES.register("steam",()->new FluidType(FluidType.Properties.create().density(-1000).viscosity(200).temperature(373).lightLevel(0).canSwim(false).canDrown(false).canPushEntity(false).canExtinguish(false).descriptionId("techguns.fluid.steam")){
        @Override public void initializeClient(java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions> consumer){consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions(){
            public ResourceLocation getStillTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/steam_still");}
            public ResourceLocation getFlowingTexture(){return ResourceLocation.fromNamespaceAndPath("techguns","blocks/steam_flow");}
        });}
    });
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STEAM=FLUIDS.register("steam",()->new BaseFlowingFluid.Source(steamProperties()));
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STEAM_FLOWING=FLUIDS.register("flowing_steam",()->new BaseFlowingFluid.Flowing(steamProperties()));
    private static BaseFlowingFluid.Properties steamProperties(){return new BaseFlowingFluid.Properties(STEAM_TYPE,STEAM,STEAM_FLOWING);}
    private static BaseFlowingFluid.Properties oilProperties(){return new BaseFlowingFluid.Properties(OIL_TYPE,OIL,OIL_FLOWING).bucket(OIL_BUCKET).block(OIL_BLOCK).slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(20).explosionResistance(100f);}
    private static BaseFlowingFluid.Properties properties(){return new BaseFlowingFluid.Properties(ACID_TYPE,ACID,ACID_FLOWING).bucket(ACID_BUCKET).block(ACID_BLOCK);}
    public static void init(IEventBus bus){net.neoforged.neoforge.common.NeoForgeMod.enableMilkFluid();TYPES.register(bus);FLUIDS.register(bus);}
    private TGFluids(){}
}
