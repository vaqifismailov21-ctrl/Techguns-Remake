package techguns.power.plant;

import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleTypes;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import techguns.capabilities.compat.Capability;
import techguns.capabilities.compat.Capabilities;
import techguns.capabilities.compat.LazyOptional;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Fusion reactor (tokamak): 5x5x3, top and bottom layers casing, the middle layer a ring of magnet coils around an
 * empty 3x3 chamber, the controller in the middle of the front of the ring. It takes IGNITION FE from outside to
 * light the plasma, then makes RATE FE per tick from the deuterium in water (WATER_USE mB per tick). Without water
 * the plasma goes out and has to be lit again.
 */
public final class FusionReactor extends PlantController {
    public static final int RATE=4000,IGNITION=2_000_000,CAPACITY=4_000_000,OUTPUT=16_000,INPUT=20_000,TANK=32_000,WATER_USE=20,WATER_TO_IGNITE=1000;
    public final FluidTank water=new FluidTank(TANK,f->f.getFluid().isSame(Fluids.WATER)){@Override protected void onContentsChanged(){setChanged();}};
    private final LazyOptional<IFluidHandler> fluids=LazyOptional.of(()->water);
    public boolean ignited;
    public FusionReactor(BlockPos pos,BlockState state){super(PlantBlocks.FUSION_ENTITY.get(),PlantKind.FUSION,pos,state,CAPACITY,OUTPUT);}
    @Override protected Map<BlockPos,Need> structure(){
        var map=map();var casing=PlantBlocks.CASING.get();var coil=PlantBlocks.COIL.get();
        for(int y=-1;y<=1;y++)for(int r=-2;r<=2;r++)for(int b=0;b<=4;b++){
            if(r==0&&y==0&&b==0)continue;
            boolean ring=Math.abs(r)==2||b==0||b==4;
            map.put(at(r,y,b),y!=0?part(casing):ring?part(coil):AIR);
        }
        return map;
    }
    @Override protected boolean takes(Direction side){return formed&&!ignited;}
    @Override protected int inputLimit(){return INPUT;}
    @Override protected boolean pushes(){return ignited;}
    @Override protected void work(){
        rate=0;
        if(!ignited){
            problem=water.getFluidAmount()<WATER_TO_IGNITE?2:energy.getEnergyStored()<IGNITION?1:0;
            if(problem==0){energy.extractEnergy(IGNITION,false);ignited=true;resetHandles();sync();}
            return;
        }
        if(water.getFluidAmount()<WATER_USE){ignited=false;problem=2;resetHandles();sync();return;}
        water.drain(WATER_USE,IFluidHandler.FluidAction.EXECUTE);
        if(energy.getEnergyStored()+RATE<=energy.getMaxEnergyStored()){produce(RATE);rate=RATE;}
        problem=rate==0?3:0;
        setChanged();
    }
    @Override protected void onUnformed(){ignited=false;}
    @Override public void effects(RandomSource random){
        if(level==null||!ignited)return;
        // discharges on the magnet coils and a faint glow over the dome
        if(random.nextInt(3)==0){double a=random.nextInt(12)*Math.PI/6;var v=point(Math.sin(a)*1.9,-0.4+random.nextDouble()*1.8,2+Math.cos(a)*1.9);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,v.x,v.y,v.z,random.nextGaussian()*0.05,random.nextGaussian()*0.05,random.nextGaussian()*0.05);}
        if(random.nextInt(8)==0){var v=point(random.nextGaussian()*0.6,2.02,2+random.nextGaussian()*0.6);level.addParticle(ParticleTypes.END_ROD,v.x,v.y,v.z,0,0.02,0);}
    }
    @Override public int value(int i){return switch(i){case 0->water.getFluidAmount();case 1->TANK;case 3->ignited?1000:(int)Math.min(999,(long)energy.getEnergyStored()*1000/IGNITION);default->0;};}
    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,Direction side){
        if(capability==Capabilities.FLUID_HANDLER)return fluids.cast();
        return super.getCapability(capability,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();fluids.invalidate();}
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.saveAdditional(tag, registries);tag.put("Water",water.writeToNBT(registries,new CompoundTag()));tag.putBoolean("Ignited",ignited);}
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.loadAdditional(tag, registries);water.readFromNBT(registries,tag.getCompound("Water"));ignited=tag.getBoolean("Ignited");}
}
