package com.aethericfrontiers.common.tile;

import net.minecraftforge.fluids.FluidTank;

/** FluidTank that notifies its owner when committed fluid changes need saving. */
class DirtyFluidTank extends FluidTank {
    private final Runnable changeListener;

    DirtyFluidTank(int capacity, Runnable changeListener) {
        super(capacity);
        this.changeListener = changeListener;
    }

    @Override
    protected void onContentsChanged() {
        if (changeListener != null) changeListener.run();
    }
}
