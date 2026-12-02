package techguns.power.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import techguns.capabilities.compat.Capability;
import techguns.capabilities.compat.LazyOptional;

/** Remembers the controller of its plant (also on the client, so clicks with buckets reach it) and hands every capability on to it while the plant is formed. */
public class PlantPartEntity extends BlockEntity implements techguns.capabilities.compat.ICapabilityHost{
    private BlockPos master;
    public PlantPartEntity(BlockPos pos,BlockState state){this(PlantBlocks.PART_ENTITY.get(),pos,state);}
    protected PlantPartEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,BlockPos pos,BlockState state){super(type,pos,state);}
    public void setMaster(BlockPos pos){master=pos==null?null:pos.immutable();setChanged();}
    public BlockPos masterPos(){return master;}
    public PlantController master(){
        if(master==null||level==null||!getBlockState().getValue(PlantPartBlock.FORMED))return null;
        return level.getBlockEntity(master) instanceof PlantController c&&c.formed?c:null;
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,Direction side){
        var c=master();return c instanceof techguns.capabilities.compat.ICapabilityHost h?h.getCapability(capability,side):LazyOptional.empty();
    }
    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries){var tag=super.getUpdateTag(registries);if(master!=null)tag.put("Master",NbtUtils.writeBlockPos(master));return tag;}
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.saveAdditional(tag, registries);if(master!=null)tag.put("Master",NbtUtils.writeBlockPos(master));}
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.loadAdditional(tag, registries);master=tag.contains("Master")?NbtUtils.readBlockPos(tag,"Master").orElse(null):null;}
}
