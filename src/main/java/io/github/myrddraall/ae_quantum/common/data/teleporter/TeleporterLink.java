package io.github.myrddraall.ae_quantum.common.data.teleporter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TeleporterLink {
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

    

}
