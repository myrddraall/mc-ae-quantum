package io.github.myrddraall.ae_quantum.common.data.teleporter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import io.github.myrddraall.ae_quantum.common.config.Config;

public class TeleporterLink {

    public enum LinkMode {
        NONE,
        ENTITY_ONEWAY_TO_A,
        ENTITY_ONEWAY_TO_B,
        ENTITY_TWOWAY,
        SPATIAL_TWOWAY
    }

    private final long _frequency;
    private final TeleporterState _stateA;
    private final TeleporterState _stateB;

    public TeleporterLink(long frequency, TeleporterState stateA, TeleporterState stateB) {
        this._frequency = frequency;
        this._stateA = stateA;
        this._stateB = stateB;
    }

    public long getFrequency() {
        return _frequency;
    }

    @Nullable
    public TeleporterState getStateA() {
        return _stateA;
    }

    @Nullable
    public TeleporterState getStateB() {
        return _stateB;
    }

    @Nullable
    public TeleporterState getOtherState(@Nonnull TeleporterState thisState) {
        if (thisState == _stateA) {
            return _stateB;
        }
        if (thisState == _stateB) {
            return _stateA;
        }
        return null;
    }

    public boolean isLinked() {
        return getLinkStatus() == LinkStatus.LINKED;
    }

    public LinkStatus getLinkStatus() {
        if (_stateA == null && _stateB == null) {
            return LinkStatus.EMPTY;
        } else if (_stateA == null || _stateB == null) {
            return LinkStatus.HALF;
        }
        return LinkStatus.LINKED;
    }

    public LinkMode getLinkMode() {
        if (!isLinked()) {
            return LinkMode.NONE;
        }
        if (_stateA.canSendSpace() && _stateB.canSendSpace() && _stateA.canRecieveSpace()
                && _stateB.canRecieveSpace()) {
            return LinkMode.SPATIAL_TWOWAY;
        }
        if (_stateA.canSendEntity() && _stateB.canRecieveEntity() && _stateB.canSendEntity()
                && _stateA.canRecieveEntity()) {
            return LinkMode.ENTITY_TWOWAY;
        }
        if (_stateA.canSendEntity() && _stateB.canRecieveEntity()) {
            return LinkMode.ENTITY_ONEWAY_TO_B;
        }
        if (_stateB.canSendEntity() && _stateA.canRecieveEntity()) {
            return LinkMode.ENTITY_ONEWAY_TO_A;
        }
        return LinkMode.NONE;
    }

    public int[] calculateOperationCost() {
        var aBlocks = (int) Math.pow(_stateA.getRange(), 3);
        var bBlocks = (int) Math.pow(_stateB.getRange(), 3);

        var aEnergyCards = _stateA.getEnergyUpgrades();
        var bEnergyCards = _stateB.getEnergyUpgrades();

        var aCostFactor = Math.max(1 - Config.teleporterCostPerCard * aEnergyCards, 0);
        var bCostFactor = Math.max(1 - Config.teleporterCostPerCard * bEnergyCards, 0);

        switch (getLinkMode()) {
            case ENTITY_ONEWAY_TO_A:
                return new int[] {
                        (int) Math.round(Config.teleportRecieveCost * bBlocks * aCostFactor),
                        (int) Math.round(Config.teleportSendCost * bBlocks * bCostFactor)
                };
            case ENTITY_ONEWAY_TO_B:
                return new int[] {
                        (int) Math.round(Config.teleportSendCost * aBlocks * aCostFactor),
                        (int) Math.round(Config.teleportRecieveCost * aBlocks * bCostFactor),
                };
            case ENTITY_TWOWAY:
                return new int[] {
                        (int) Math.round(Config.teleportSendCost * aBlocks * aCostFactor),
                        (int) Math.round(Config.teleportSendCost * bBlocks * bCostFactor),
                };
            case SPATIAL_TWOWAY:
                return new int[] {
                        (int) Math.round(Config.teleportSwapCost * aBlocks * aCostFactor),
                        (int) Math.round(Config.teleportSwapCost * bBlocks * bCostFactor),
                };
            default:
                return new int[] { 0, 0 };
        }
    }

    public boolean hasSufficientEnergyForOperation() {
        var costs = calculateOperationCost();
        return (_stateA != null && _stateA.getCapacitorCharge() >= costs[0]) &&
                (_stateB != null && _stateB.getCapacitorCharge() >= costs[1]);

    }

}
