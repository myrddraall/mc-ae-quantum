package io.github.myrddraall.ae_quantum.common.parts;

import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.core.AppEng;
import appeng.items.parts.PartModels;
import appeng.parts.PartModel;
// import appeng.parts.AEBasePart;
import appeng.parts.automation.UpgradeablePart;

public class TestPart extends UpgradeablePart implements IGridTickable {

    @PartModels
    private static final IPartModel MODELS = new PartModel(AppEng.makeId("part/energy_acceptor"));

    public TestPart(IPartItem<?> partItem) {
        super(partItem);
        // ResourceLocation a = PlaneModels.MODEL_CHASSIS_ON;
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {

    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return null;
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        return null;
    }

}
