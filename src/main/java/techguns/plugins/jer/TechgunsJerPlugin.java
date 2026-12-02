package techguns.plugins.jer;

import jeresources.api.IJERAPI;
import jeresources.api.IJERPlugin;
import jeresources.api.JERPlugin;
import jeresources.api.distributions.DistributionBase;
import net.minecraft.util.RandomSource;
import techguns.world.LegacyOreFeature;
import jeresources.api.drop.LootDrop;
import jeresources.api.restrictions.Restriction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import techguns.TGWorld;
import techguns.world.OreKind;

/**
 * Just Enough Resources pages: what Techguns structure chests can hold and where Techguns ores generate.
 * JER may call the plugin while mods are still being constructed, before blocks exist, so client setup hands the plugin JER's API
 * again: chests are registered by whichever call comes first, ores by the first call that finds the ore blocks registered.
 */
@JERPlugin
public final class TechgunsJerPlugin implements IJERPlugin {
    /** Every chest loot table the Techguns structures use. JER prints the name beside the chest in about 100 pixels, so the names are short. */
    static final String[] CHESTS={"aircraftcarrier","castle","end_building","end_floating_ship","factory_building","factory_building_big","gasstation",
            "militarybase_barracks","militarybase_bunker","nether_building_common","nether_building_trap","nether_cluster_secret","nether_submarine_common",
            "nether_submarine_rare","policestation","small_trainstation","survivor_hideout","train_green","train_head","train_orange","train_red"};
    /** Military crates found in the structures: breaking one drops its block loot table. */
    static final String[] CRATES={"military_crate_ammo","military_crate_armor","military_crate_explosives","military_crate_generic","military_crate_gun","military_crate_medical"};

    private static boolean chestsRegistered,oresRegistered;

    /** Called from client setup only when JER is loaded: by then every block exists, so the ore pages can be filled. */
    public static void registerDirectly(){
        try{
            var api=(IJERAPI)Class.forName("jeresources.compatibility.api.JERAPI").getMethod("getInstance").invoke(null);
            if(api!=null)new TechgunsJerPlugin().receive(api);
        }catch(ReflectiveOperationException|LinkageError e){
            techguns.Techguns.LOGGER.warn("Just Enough Resources found, but its API could not be reached: {}",e.toString());
        }
    }

    /** May come during mod construction, before the ore blocks are registered; the ores are then added at client setup. */
    @Override public synchronized void receive(IJERAPI api){
        if(!chestsRegistered){
            chestsRegistered=true;
            var dungeons=api.getDungeonRegistry();
            for(String chest:CHESTS){
                String category="techguns:chests/"+chest;
                dungeons.registerCategory(category,"techguns.jer.chest."+chest);
                dungeons.registerChest(category,net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("techguns","chests/"+chest)));
            }
            for(String crate:CRATES){
                String category="techguns:blocks/"+crate;
                dungeons.registerCategory(category,"techguns.jer.crate."+crate);
                dungeons.registerChest(category,net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,ResourceLocation.fromNamespaceAndPath("techguns","blocks/"+crate)));
            }
        }
        if(!oresRegistered&&TGWorld.ORES.size()==OreKind.values().length&&TGWorld.ORES.values().stream().allMatch(net.neoforged.neoforge.registries.DeferredHolder::isBound)){
            oresRegistered=true;
            var worldGen=api.getWorldGenRegistry();
            for(OreKind kind:OreKind.values()){
                if(!kind.enabled())continue;
                var ore=new ItemStack(TGWorld.ORES.get(kind).get());
                var restriction = new Restriction(jeresources.api.restrictions.DimensionRestriction.OVERWORLD);
                var raw = switch (kind) {
                    case LEAD -> new ItemStack(TGWorld.ITEMS.get("raw_lead").get());
                    case TIN -> new ItemStack(TGWorld.ITEMS.get("raw_tin").get());
                    default -> ItemStack.EMPTY;
                };
                float[] total = expectedDensity(kind);
                worldGen.register(ore, new HostDistribution(total, false), restriction, new LootDrop(raw.isEmpty() ? ore : raw));
                if (TGWorld.DEEP_ORES.containsKey(kind)) {
                    var deep = new ItemStack(TGWorld.DEEP_ORES.get(kind).get());
                    worldGen.register(deep, new HostDistribution(total, true), restriction, new LootDrop(raw.isEmpty() ? deep : raw));
                }
            }
        }
    }

    // Sample the generator's actual shapes, then average over every possible vein origin.
    private static float[] expectedDensity(OreKind kind) {
        float[] density = new float[320]; // JER indexes Y=-64 at zero.
        int samples = 256;
        var random = RandomSource.create(91823L);
        var offsets = new java.util.HashMap<Integer, Integer>();
        for (int i = 0; i < samples; i++) {
            int size = kind.veinBase + random.nextInt(kind.veinRandom);
            for (var pos : LegacyOreFeature.veinShape(random, size)) {
                offsets.merge(pos.getY(), 1, Integer::sum);
            }
        }
        float weight = (float) kind.attempts / (samples * 256 * (kind.maxY - kind.minY));
        for (int origin = kind.minY; origin < kind.maxY; origin++) {
            for (var layer : offsets.entrySet()) {
                int index = origin + layer.getKey() + 64;
                if (index >= 0 && index < density.length) density[index] += weight * layer.getValue();
            }
        }
        return density;
    }

    private static final class HostDistribution extends DistributionBase {
        HostDistribution(float[] total, boolean deep) {
            super(total.clone());
            float[] distribution = getDistribution();
            float peak = 0;
            for (int i = 0; i < distribution.length; i++) {
                int y = i - 64;
                // Vanilla Overworld gradually replaces deepslate with stone between Y=0 and Y=8.
                float deepslate = Math.max(0, Math.min(1, (8 - y) / 8f));
                distribution[i] *= deep ? deepslate : 1 - deepslate;
                if (distribution[i] > peak) {
                    peak = distribution[i];
                    bestHeight = y;
                }
            }
        }
    }
}
