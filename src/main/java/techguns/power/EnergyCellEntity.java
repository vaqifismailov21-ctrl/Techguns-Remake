package techguns.power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Stores energy: takes it on every side but the front and gives it through the front only. */
public final class EnergyCellEntity extends EnergySource {
    private final int transfer;
    public EnergyCellEntity(BlockPos pos,BlockState state){
        super(PowerBlocks.ENERGY_CELL_ENTITY.get(),pos,state,state.getBlock() instanceof EnergyCellBlock cell?cell.capacity():PowerBlocks.CELL_CAPACITY,state.getBlock() instanceof EnergyCellBlock cell?cell.transfer():PowerBlocks.CELL_TRANSFER);
        transfer=state.getBlock() instanceof EnergyCellBlock cell?cell.transfer():PowerBlocks.CELL_TRANSFER;
    }
    private Direction front(){return getBlockState().getValue(EnergyCellBlock.FACING);}
    @Override protected boolean gives(Direction side){return side==null||side==front();}
    @Override protected boolean takes(Direction side){return side==null||side!=front();}
    @Override protected int inputLimit(){return transfer;}
    private int signal=-1;
    /** Comparator signal: 0 when empty, 1..15 with the charge. */
    public int signal(){int e=energy.getEnergyStored();return e<=0?0:1+(int)(14L*e/energy.getMaxEnergyStored());}
    public void tick(){
        distribute();
        int now=signal();if(now!=signal&&level!=null){signal=now;level.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());}
        int charge=EnergyCellBlock.chargeLevel(energy.getEnergyStored(),energy.getMaxEnergyStored());
        if(level!=null&&getBlockState().getValue(EnergyCellBlock.CHARGE)!=charge)level.setBlock(worldPosition,getBlockState().setValue(EnergyCellBlock.CHARGE,charge),3);
    }
    @Override protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components){super.collectImplicitComponents(components);if(energy.getEnergyStored()>0)components.set(techguns.TGDataComponents.ENERGY.get(),energy.getEnergyStored());}
    @Override protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput input){super.applyImplicitComponents(input);int stored=input.getOrDefault(techguns.TGDataComponents.ENERGY.get(),0);if(stored>0&&energy.getEnergyStored()==0)energy.receiveEnergy(stored,false);}
}
