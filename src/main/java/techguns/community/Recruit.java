package techguns.community;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import techguns.entities.npcs.ArmySoldier;
import techguns.items.guns.GenericGun;

@EventBusSubscriber(modid="techguns")
public final class Recruit extends Item {
    private static final String OWNER="TechgunsRecruitOwner";
    public Recruit(){super(new Item.Properties().stacksTo(16));}
    public static boolean allied(Entity e){return e instanceof ArmySoldier && e.getPersistentData().hasUUID(OWNER);}
    @Override public InteractionResult useOn(UseOnContext c){
        var player=c.getPlayer();var level=c.getLevel();
        if(player==null)return InteractionResult.PASS;
        if(level.isClientSide)return InteractionResult.SUCCESS;
        var pos=c.getClickedPos().relative(c.getClickedFace());
        var type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("techguns","armysoldier"));
        if(type==null || !(type.create(level) instanceof ArmySoldier soldier))return InteractionResult.FAIL;
        soldier.moveTo(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5,player.getYRot(),0);
        if(!level.noCollision(soldier))return InteractionResult.FAIL;
        soldier.getPersistentData().putUUID(OWNER,player.getUUID());
        soldier.setCustomName(net.minecraft.network.chat.Component.translatable("entity.techguns.recruited_guard"));
        soldier.setPersistenceRequired();soldier.setCombatTask();
        if(!level.addFreshEntity(soldier))return InteractionResult.FAIL;
        if(!player.getAbilities().instabuild)c.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide || !allied(e.getEntity()))return;
        var mob=(ArmySoldier)e.getEntity();
        mob.targetSelector.removeAllGoals(g->true);
        mob.targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(mob,Monster.class,true,t->!allied(t)));
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent e){
        if(allied(e.getEntity()) && (e.getNewAboutToBeSetTarget() instanceof Player || allied(e.getNewAboutToBeSetTarget())))e.setNewAboutToBeSetTarget(null);
    }
    @SubscribeEvent public static void equip(PlayerInteractEvent.EntityInteract e){
        if(!allied(e.getTarget()))return;
        var mob=(ArmySoldier)e.getTarget();var p=e.getEntity();var stack=e.getItemStack();
        if(!p.getUUID().equals(mob.getPersistentData().getUUID(OWNER)))return;
        EquipmentSlot slot;
        if(stack.getItem() instanceof ArmorItem armor)slot=armor.getEquipmentSlot();
        else if(stack.getItem() instanceof GenericGun || stack.isEmpty() && p.isShiftKeyDown())slot=EquipmentSlot.MAINHAND;
        else return;
        if(!e.getLevel().isClientSide){
            var old=mob.getItemBySlot(slot);
            var replacement=stack.copy();if(!replacement.isEmpty())replacement.setCount(1);
            mob.setItemSlot(slot,replacement);mob.setDropChance(slot,2F);
            if(!p.getAbilities().instabuild)stack.shrink(1);
            if(!old.isEmpty() && !p.getInventory().add(old))p.drop(old,false);
        }
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));e.setCanceled(true);
    }
}

