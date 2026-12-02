package techguns.fluids;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import techguns.capabilities.compat.Capability;
import techguns.capabilities.compat.Capabilities;
import techguns.capabilities.compat.LazyOptional;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Fluid tank: holds one fluid of any kind; buckets, machines and fluid pipes fill and drain it from every side. */
public class FluidTankEntity extends BlockEntity implements techguns.capabilities.compat.ICapabilityHost {
    public static final int CAPACITY = 32000;
    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override protected void onContentsChanged() { changed(); }
    };
    private LazyOptional<FluidTank> handler = LazyOptional.of(() -> tank);
    private int lastSent = -1;
    public FluidTankEntity(BlockPos pos, BlockState state) { super(FluidPipes.TANK_ENTITY.get(), pos, state); }

    private void changed() {
        setChanged();
        if (level == null || level.isClientSide) return;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        // the renderer only needs a new level when it moved by a visible step, so pipes trickling in do not flood packets
        int step = tank.getFluidAmount() * 64 / CAPACITY + (tank.isEmpty() ? 0 : 1);
        if (step != lastSent || tank.isEmpty()) { lastSent = step; level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
    }
    public int comparator() { return tank.isEmpty() ? 0 : 1 + tank.getFluidAmount() * 14 / CAPACITY; }

    @Override public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) { super.loadAdditional(tag,registries); tank.readFromNBT(techguns.util.TGItemNbt.registries(),tag.getCompound("Tank")); }
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) { super.saveAdditional(tag,registries); tag.put("Tank", tank.writeToNBT(techguns.util.TGItemNbt.registries(),new CompoundTag())); }
    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) { return saveWithoutMetadata(registries); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == Capabilities.FLUID_HANDLER) return handler.cast();
        return LazyOptional.empty();
    }
    @Override public void invalidateCaps() { invalidateCapabilities(); handler.invalidate(); }
    @Override public void reviveCaps() { handler = LazyOptional.of(() -> tank); }
    @Override protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!tank.isEmpty()) components.set(techguns.TGDataComponents.TANK.get(), tank.getFluid().copy());
    }
    @Override protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        var contents = input.get(techguns.TGDataComponents.TANK.get());
        if (contents != null) tank.setFluid(contents.copy());
    }
    public FluidStack fluid() { return tank.getFluid(); }
}
