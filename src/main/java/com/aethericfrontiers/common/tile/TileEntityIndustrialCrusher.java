package com.aethericfrontiers.common.tile;

import com.aethericfrontiers.common.recipe.MachineRecipes;
import mekanism.api.energy.IStrictEnergyAcceptor;
import mekanism.api.energy.IStrictEnergyOutputter;
import mekanism.api.energy.IStrictEnergyStorage;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;

public final class TileEntityIndustrialCrusher extends TileEntityInventoryBase implements ITickable,
        IStrictEnergyAcceptor, IStrictEnergyOutputter, IStrictEnergyStorage {
    private static final double ENERGY_CAPACITY=16000.0D, MAX_RECEIVE=600.0D;
    private double energy;
    private int progress;
    public TileEntityIndustrialCrusher(){super(2);}
    @Override public void update(){
        if(world==null||world.isRemote)return;
        MachineRecipes.CrusherRecipe recipe=MachineRecipes.findCrusherRecipe(getStackInSlot(0));
        if(recipe==null){if(progress!=0){progress=0;markDirty();}return;}
        ItemStack output=getStackInSlot(1),result=recipe.getOutput();
        if(!output.isEmpty()&&(!ItemStack.areItemsEqual(output,result)
                ||!ItemStack.areItemStackTagsEqual(output,result)
                ||output.getCount()+result.getCount()>Math.min(getInventoryStackLimit(),output.getMaxStackSize())))return;
        if(energy<recipe.getEnergyPerTick())return;
        energy=Math.max(0.0D,energy-recipe.getEnergyPerTick());progress++;
        if(progress>=recipe.getProcessTicks()){
            getStackInSlot(0).shrink(1);
            if(output.isEmpty())inventory.set(1,result);else output.grow(result.getCount());
            progress=0;markDirty();
        }else if(world.getTotalWorldTime()%20L==0L)markDirty();
    }
    @Override public boolean isItemValidForSlot(int index,ItemStack stack){return index==0&&MachineRecipes.findCrusherRecipe(stack)!=null;}
    @Override public boolean canInsertItem(int index,ItemStack stack,EnumFacing side){return index==0&&isItemValidForSlot(index,stack);}
    @Override public boolean canExtractItem(int index,ItemStack stack,EnumFacing side){return index==1;}
    @Override public int getField(int id){return id==0?getEnergyStored():id==1?progress:0;}
    @Override public void setField(int id,int value){if(id==0)energy=Math.max(0,Math.min(ENERGY_CAPACITY,value));else if(id==1)progress=Math.max(0,Math.min(200,value));}
    @Override public int getFieldCount(){return 2;}
    public int getProgress(){return progress;}
    public int getMaxProgress(){MachineRecipes.CrusherRecipe r=MachineRecipes.findCrusherRecipe(getStackInSlot(0));return r==null?80:r.getProcessTicks();}
    public int getEnergyStored(){return (int)Math.round(energy);}
    public int getEnergyCapacity(){return (int)ENERGY_CAPACITY;}
    @Override public boolean canOutputEnergy(EnumFacing side){return false;}
    @Override public double pullEnergy(EnumFacing side,double amount,boolean simulate){return 0.0D;}
    @Override public boolean canReceiveEnergy(EnumFacing side){return side!=null&&energy<ENERGY_CAPACITY;}
    @Override public double acceptEnergy(EnumFacing side,double amount,boolean simulate){
        if(!canReceiveEnergy(side)||amount<=0)return 0.0D;
        double accepted=Math.max(0.0D,Math.min(amount,Math.min(MAX_RECEIVE,ENERGY_CAPACITY-energy)));
        if(!simulate&&accepted>0.0D){energy+=accepted;markDirty();}return accepted;
    }
    @Override public double getEnergy(){return energy;}
    @Override public void setEnergy(double value){energy=Math.max(0.0D,Math.min(ENERGY_CAPACITY,value));markDirty();}
    @Override public double getMaxEnergy(){return ENERGY_CAPACITY;}
    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag){
        super.writeToNBT(tag);tag.setDouble("MekanismJoules",energy);tag.setInteger("Progress",progress);return tag;
    }
    @Override public void readFromNBT(NBTTagCompound tag){
        super.readFromNBT(tag);
        double saved=tag.hasKey("MekanismJoules")?tag.getDouble("MekanismJoules"):tag.getInteger("ForgeEnergy");
        energy=Math.max(0.0D,Math.min(ENERGY_CAPACITY,saved));progress=Math.max(0,Math.min(200,tag.getInteger("Progress")));
    }
    @Override public boolean hasCapability(Capability<?> capability,EnumFacing side){
        return capability==Capabilities.ENERGY_ACCEPTOR_CAPABILITY
                ||capability==Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                ||capability==Capabilities.ENERGY_STORAGE_CAPABILITY||super.hasCapability(capability,side);
    }
    @SuppressWarnings("unchecked")
    @Override public <T>T getCapability(Capability<T> capability,EnumFacing side){
        if(capability==Capabilities.ENERGY_ACCEPTOR_CAPABILITY||capability==Capabilities.ENERGY_OUTPUTTER_CAPABILITY
                ||capability==Capabilities.ENERGY_STORAGE_CAPABILITY)return (T)this;
        return super.getCapability(capability,side);
    }
}
