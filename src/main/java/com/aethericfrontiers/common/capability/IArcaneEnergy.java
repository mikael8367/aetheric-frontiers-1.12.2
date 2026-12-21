package com.aethericfrontiers.common.capability;

/** A small, side-independent energy channel used by arcane machines. */
public interface IArcaneEnergy {
    int receiveArcane(int maximum, boolean simulate);

    int extractArcane(int maximum, boolean simulate);

    int getArcaneStored();

    int getMaxArcaneStored();

    void setArcaneStored(int amount);
}
