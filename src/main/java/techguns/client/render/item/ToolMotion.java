package techguns.client.render.item;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemDisplayContext;
import techguns.items.guns.*;
public final class ToolMotion {
    // Keep one piston stroke per holder. A tap can start a stroke only after the previous return.
    private static final java.util.Map<net.minecraft.world.entity.LivingEntity, Double> hammerStarts =
            new java.util.WeakHashMap<>();

    private static float hammerProgress(net.minecraft.world.entity.LivingEntity holder, double now, boolean active) {
        Double start = hammerStarts.get(holder);
        if (start == null || now < start || now - start >= 9.0) {
            if (!active) {
                hammerStarts.remove(holder);
                return 0;
            }
            start = now;
            hammerStarts.put(holder, start);
        }
        return (float)((now - start) / 9.0);
    }

    public static float progress(float previous,GenericGun gun,ItemDisplayContext view){
        if(!(gun instanceof MiningGun tool) || (tool.tool()!=MiningGun.Tool.MININGDRILL && tool.tool()!=MiningGun.Tool.POWERHAMMER))return previous;
        boolean first=view.firstPerson();
        if(!first && view!=ItemDisplayContext.THIRD_PERSON_LEFT_HAND && view!=ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)return previous;
        Minecraft mc=Minecraft.getInstance();
        var holder=first?mc.player:GunRenderContext.holder();
        boolean triggered=holder!=null && holder==mc.player && mc.screen==null && holder.getMainHandItem().getItem()==gun && (techguns.client.ClientWeaponEvents.isMainTriggerHeld() || mc.options.keyAttack.isDown());
        if (holder != null && tool.tool() == MiningGun.Tool.POWERHAMMER) {
            boolean active = triggered || holder.swinging || holder.isUsingItem() && holder.getUseItem().getItem() == gun;
            return hammerProgress(holder, (double)holder.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true), active);
        }
        if(holder==null || !(triggered || holder.swinging || holder.isUsingItem() && holder.getUseItem().getItem()==gun))return previous;
        float period=tool.tool()==MiningGun.Tool.MININGDRILL?5F:9F;
        return ((holder.tickCount%(int)period)+mc.getTimer().getGameTimeDeltaPartialTick(true))/period;
    }
}

