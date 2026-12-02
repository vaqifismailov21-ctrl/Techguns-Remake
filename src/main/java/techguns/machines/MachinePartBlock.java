package techguns.machines;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import techguns.network.NetworkHooks;
public final class MachinePartBlock extends BaseEntityBlock {
    /** 1.21.1 block codec (blocks are never decoded from data; the codec returns this instance). */
    @Override protected com.mojang.serialization.MapCodec<MachinePartBlock> codec(){return com.mojang.serialization.MapCodec.unit(this);}
    /** Menus open from use() with the block position; the vanilla spectator path opened them without it and the client crashed. */
    @Override public net.minecraft.world.MenuProvider getMenuProvider(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.Level level,net.minecraft.core.BlockPos pos){return null;}
    public final boolean glass;
    public final boolean reactor;
    public MachinePartBlock(boolean glass){this(glass,false);}
    public MachinePartBlock(boolean glass,boolean reactor){super(Properties.of().strength(4,20).sound(glass?SoundType.GLASS:SoundType.METAL).noOcclusion().dynamicShape().isViewBlocking((st,l,p)->false).isSuffocating((st,l,p)->false));this.glass=glass;this.reactor=reactor;registerDefaultState(stateDefinition.any().setValue(MachineBlock.FORMED,false).setValue(PipeBlock.NORTH,false).setValue(PipeBlock.SOUTH,false).setValue(PipeBlock.EAST,false).setValue(PipeBlock.WEST,false).setValue(PipeBlock.UP,false).setValue(PipeBlock.DOWN,false));}
    /** Glass like vanilla glass: the faces between two glass parts are not drawn (they fought each other and flickered). */
    @Override public boolean skipRendering(BlockState state,BlockState adjacent,Direction side){return glass&&adjacent.is(this)||super.skipRendering(state,adjacent,side);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(MachineBlock.FORMED,PipeBlock.NORTH,PipeBlock.SOUTH,PipeBlock.EAST,PipeBlock.WEST,PipeBlock.UP,PipeBlock.DOWN);}
    /** Glass joins with neighbouring glass of the same kind: the frame edges between them are left out, so a wall reads as one window. */
    private BlockState connect(BlockState state,LevelAccessor level,BlockPos pos){
        if(!glass)return state;
        for(var side:Direction.values())state=state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side),level.getBlockState(pos.relative(side)).is(this));
        return state;
    }
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context){return connect(defaultBlockState(),context.getLevel(),context.getClickedPos());}
    @Override public BlockState updateShape(BlockState state,Direction side,BlockState other,LevelAccessor level,BlockPos pos,BlockPos otherPos){return glass?state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side),other.is(this)):state;}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new MachinePartEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,techguns.TGFabricator.ENTITY.get(),(l,p,s,part)->{if(l.getGameTime()%20==0)part.validateLink();});}
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){if(reactor&&state.getValue(MachineBlock.FORMED)&&level.getBlockEntity(pos) instanceof MachinePartEntity part&&part.master()!=null){var master=part.master();var center=master.getBlockPos().relative(master.getBlockState().getValue(MachineBlock.FACING));int x=pos.getX()-center.getX(),z=pos.getZ()-center.getZ(),y=pos.getY()-center.getY();double margin=y==0?0.25:0.45;return box(x<0?margin*16:0,0,z<0?margin*16:0,x>0?(1-margin)*16:16,y==3?10.4:16,z>0?(1-margin)*16:16);}return glass&&state.getValue(MachineBlock.FORMED)?box(0,0,0,16,14.4,16):super.getShape(state,level,pos,context);}
    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack tgHeldStack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){return techguns.util.TGInteraction.item(legacyUse(state,level,pos,player,hand,hit));}
    public InteractionResult legacyUse(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){if(level.getBlockEntity(pos) instanceof MachinePartEntity part&&part.master()!=null){var master=part.master();if(!level.isClientSide&&player instanceof ServerPlayer server&&master.access.allows(player))NetworkHooks.openScreen(server,master,master.getBlockPos());return InteractionResult.sidedSuccess(level.isClientSide);}return InteractionResult.PASS;}
    @Override public void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){if(state.getBlock()!=next.getBlock()&&!level.isClientSide&&level.getBlockEntity(pos) instanceof MachinePartEntity part&&part.master()!=null)part.master().unformStructure();super.onRemove(state,level,pos,next,moving);}
    /** Like the original machines (isOpaqueCube false): light and sky light pass, no ambient occlusion shadow. */
    @Override public float getShadeBrightness(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos pos){return 1.0f;}
    @Override public boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos pos){return true;}
    @Override public int getLightBlock(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos pos){return 0;}
}
