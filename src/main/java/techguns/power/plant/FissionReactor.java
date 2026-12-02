package techguns.power.plant;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import techguns.capabilities.compat.Capability;
import techguns.capabilities.compat.Capabilities;
import techguns.capabilities.compat.LazyOptional;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import techguns.TGConfig;
import techguns.TGItems;
import techguns.TGRadiationSystem;

/**
 * Fission reactor: 3x3x3 of casing (reactor glass allowed in the middle of each side) with an empty core, the
 * controller in the middle of the front. Burns nuclear micro reactors (three times their energy compared with the
 * small generator) at RATE FE per tick. It only runs with water in the tank (WATER_USE mB per tick cools it).
 * At HEAT_MAX it shuts down until it has cooled to half, or explodes when nuclearGeneratorExplodes is set.
 */
public final class FissionReactor extends PlantController {
    public static final int RATE=1500,CELL_ENERGY=14_400_000,CAPACITY=1_000_000,OUTPUT=6000,TANK=16_000,WATER_USE=10,HEAT_MAX=1000;
    public final ItemStackHandler slots=new ItemStackHandler(2){
        @Override public boolean isItemValid(int slot,ItemStack stack){return slot==0&&stack.is(TGItems.NUCLEAR_POWERCELL.get());}
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    private final IItemHandler automation=new IItemHandler(){
        @Override public int getSlots(){return 2;}
        @Override public ItemStack getStackInSlot(int slot){return slots.getStackInSlot(slot);}
        @Override public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){return slot==0?slots.insertItem(0,stack,simulate):stack;}
        @Override public ItemStack extractItem(int slot,int amount,boolean simulate){return slot==1?slots.extractItem(1,amount,simulate):ItemStack.EMPTY;}
        @Override public int getSlotLimit(int slot){return 64;}
        @Override public boolean isItemValid(int slot,ItemStack stack){return slots.isItemValid(slot,stack);}
    };
    public final FluidTank water=new FluidTank(TANK,f->f.getFluid().isSame(Fluids.WATER)){@Override protected void onContentsChanged(){setChanged();}};
    private final LazyOptional<IItemHandler> items=LazyOptional.of(()->automation);
    private final LazyOptional<net.neoforged.neoforge.fluids.capability.IFluidHandler> fluids=LazyOptional.of(()->water);
    public int fuel,heat;public boolean overheated;
    public FissionReactor(BlockPos pos,BlockState state){super(PlantBlocks.FISSION_ENTITY.get(),PlantKind.FISSION,pos,state,CAPACITY,OUTPUT);}
    @Override protected Map<BlockPos,Need> structure(){
        var map=map();var casing=PlantBlocks.CASING.get();var glass=PlantBlocks.GLASS.get();
        for(int y=-1;y<=1;y++)for(int r=-1;r<=1;r++)for(int b=0;b<=2;b++){
            if(r==0&&y==0&&b==0)continue;
            int outer=(Math.abs(r)==1?1:0)+(Math.abs(y)==1?1:0)+(b!=1?1:0);
            map.put(at(r,y,b),outer==0?AIR:outer==1?either(casing,glass):part(casing));
        }
        return map;
    }
    public boolean running(){return fuel>0&&!overheated;}
    @Override protected void work(){
        if(!overheated&&fuel<=0&&water.getFluidAmount()>=WATER_USE&&energy.getEnergyStored()+RATE<=energy.getMaxEnergyStored()){
            var input=slots.getStackInSlot(0);var output=slots.getStackInSlot(1);var spent=new ItemStack(TGItems.NUCLEAR_POWERCELL_EMPTY.get());
            if(!input.isEmpty()&&(output.isEmpty()||ItemStack.isSameItemSameComponents(output,spent)&&output.getCount()<output.getMaxStackSize())){
                input.shrink(1);slots.setStackInSlot(0,input);fuel=CELL_ENERGY;
                if(output.isEmpty())slots.setStackInSlot(1,spent);else{output.grow(1);slots.setStackInSlot(1,output);}
            }
        }
        boolean working=running()&&water.getFluidAmount()>=WATER_USE&&energy.getEnergyStored()+RATE<=energy.getMaxEnergyStored();
        rate=0;
        if(working){int made=Math.min(RATE,fuel);fuel-=made;produce(made);rate=made;heat+=2;}
        boolean cooled=water.getFluidAmount()>=WATER_USE&&(working||heat>0);
        if(cooled){water.drain(WATER_USE,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);heat-=3;}else if(!working)heat-=1;
        heat=Math.max(0,heat);
        if(heat>=HEAT_MAX){
            if(TGConfig.nuclearGeneratorExplodes){var c=at(0,0,1);unform();level.explode(null,c.getX()+.5,c.getY()+.5,c.getZ()+.5,12,Level.ExplosionInteraction.BLOCK);return;}
            overheated=true;
        }
        if(overheated&&heat<=HEAT_MAX/2)overheated=false;
        problem=overheated?3:fuel<=0&&slots.getStackInSlot(0).isEmpty()?1:water.getFluidAmount()<WATER_USE?2:0;
        if(working&&level.getGameTime()%20==0&&TGRadiationSystem.isEnabled())TGRadiationSystem.applyRadToEntities(this,6,200,3,2,1);
        setChanged();
    }
    @Override public void effects(RandomSource random){
        if(level==null)return;
        // steam out of the two stacks, now and then a hiss from the back valve
        for(double[] c:new double[][]{{-1.15,0.15},{1.15,1.85}})if(random.nextInt(2)==0){var v=point(c[0]+random.nextGaussian()*0.06,2.88,c[1]+random.nextGaussian()*0.06);
            level.addParticle(ParticleTypes.CLOUD,v.x,v.y,v.z,random.nextGaussian()*0.005,0.08+random.nextDouble()*0.04,random.nextGaussian()*0.005);}
        if(random.nextInt(20)==0){var v=point(0,2.26,2.58);for(int i=0;i<5;i++)level.addParticle(ParticleTypes.CLOUD,v.x,v.y,v.z,random.nextGaussian()*0.03,0.03,0.04+random.nextDouble()*0.03);}
        if(overheated&&random.nextInt(2)==0){var v=point(random.nextGaussian()*0.8,2.4,1+random.nextGaussian()*0.8);level.addParticle(ParticleTypes.LARGE_SMOKE,v.x,v.y,v.z,0,0.05,0);}
    }
    @Override public int value(int i){return switch(i){case 0->water.getFluidAmount();case 1->TANK;case 2->heat;case 3->(int)((long)fuel*1000/CELL_ENERGY);default->0;};}
    @Override public ItemStackHandler slots(){return slots;}
    @Override public void dropContents(){if(level==null)return;for(int i=0;i<slots.getSlots();i++)net.minecraft.world.Containers.dropItemStack(level,worldPosition.getX(),worldPosition.getY(),worldPosition.getZ(),slots.getStackInSlot(i));}
    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability,Direction side){
        if(capability==Capabilities.ITEM_HANDLER)return items.cast();
        if(capability==Capabilities.FLUID_HANDLER)return fluids.cast();
        return super.getCapability(capability,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();items.invalidate();fluids.invalidate();}
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.saveAdditional(tag, registries);tag.put("Slots",slots.serializeNBT(registries));tag.put("Water",water.writeToNBT(registries,new CompoundTag()));tag.putInt("Fuel",fuel);tag.putInt("Heat",heat);tag.putBoolean("Overheated",overheated);}
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.loadAdditional(tag, registries);slots.deserializeNBT(registries,tag.getCompound("Slots"));water.readFromNBT(registries,tag.getCompound("Water"));fuel=tag.getInt("Fuel");heat=tag.getInt("Heat");overheated=tag.getBoolean("Overheated");}
}
