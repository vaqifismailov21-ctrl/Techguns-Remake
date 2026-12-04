package techguns.client;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import techguns.TGPackets;
import techguns.capabilities.TGExtendedPlayer;
import techguns.items.armors.AccessoryItem;
import techguns.keybind.TGKeybindsID;
@Mod.EventBusSubscriber(modid="techguns",value=Dist.CLIENT)
public final class ClientEquipmentInput {
    private static net.minecraft.client.player.LocalPlayer lastPlayer;
    private static boolean lastJump;
    @SubscribeEvent public static void steering(net.minecraftforge.client.event.MovementInputUpdateEvent event){if(event.getEntity().isLocalPlayer())AccessoryItem.glideSteering(event.getEntity(),event.getInput().leftImpulse,event.getInput().forwardImpulse);}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.START)return;var game=Minecraft.getInstance();var player=game.player;
        if (player == null) {
            lastPlayer = null;
            lastJump = false;
            return;
        }
        var state = TGExtendedPlayer.find(player).orElse(null);
        if (state == null) return;
        boolean jetpack = state.hasJetpackEquipped();
        boolean pressed=jetpack&&state.enableJetpack&&player.isAlive()&&game.screen==null&&game.options.keyJump.isDown();
        if (player != lastPlayer || lastJump != pressed) {
            lastPlayer = player;
            lastJump = pressed;
            state.setJumpkeyPressed(pressed);
            TGPackets.sendKey(pressed ? TGKeybindsID.JETPACK_BOOST_START : TGKeybindsID.JETPACK_BOOST_STOP, false);
        }
    }
    private ClientEquipmentInput(){}
}
