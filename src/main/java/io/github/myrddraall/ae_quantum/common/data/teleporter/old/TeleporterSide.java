// package io.github.myrddraall.ae_quantum.common.data.teleporter.old;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

// import appeng.api.parts.IPartHost;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.LinkStatus;
// import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterState;
// import net.minecraft.core.BlockPos;
// import net.minecraft.core.Direction;
// import net.minecraft.core.registries.Registries;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.resources.ResourceKey;
// import net.minecraft.resources.ResourceLocation;
// import net.minecraft.server.level.ServerLevel;
// import net.minecraft.world.level.Level;

// public class TeleporterSide {
//     private static final Logger logger = LoggerFactory.getLogger(TeleporterSide.class);

//     private final ServerLevel _overworld;
//     private long _id = 0;
//     private long _frequency = 0;
//     private ITeleporterPad _pad = null;
//     private TeleporterState _state = null;

//     public TeleporterSide(ServerLevel overworld, CompoundTag tag) {
//         this._overworld = overworld;
//         this.deserializeNBT(tag);
//     }

//     public TeleporterSide(ServerLevel overworld, ITeleporterPad pad) {
//         this._overworld = overworld;
//         updateFrom(pad);
//     }

//     public void updateFrom(ITeleporterPad pad) {
//         _pad = pad;
//         _id = pad.getTeleporterId();
//         _state = pad.getTeleporterState();
//         markDirty();
//     }

//     public ITeleporterPad getPad() {
//         if (_pad == null) {
//             var pos = this.getPosition();
//             var dim = this.createDimensionKey();
//             if (pos != null && dim != null) {
//                 var level = _overworld.getServer().getLevel(dim);
//                 if (level != null) {
//                     var be = level.getBlockEntity(pos);
//                     if (be instanceof IPartHost partHost) {
//                         var part = partHost.getPart(_state.getSide());
//                         if (part instanceof ITeleporterPad pad) {
//                             updateFrom(pad);
//                         }
//                     }
//                 }
//             }
//         }
//         if (_pad == null) {
//             logger.error("Error: Teleporter pad: " + getId() + " cannot be linked to frequency: " + getFrequency()
//                     + ", pad not found in dimension: " + getDimensionId() + " at position: " + getPosition());
//             logger.error("Removing teleporter pad: " + getId() + " from frequency: " + getFrequency());
//             _state = null;
//         }
//         return _pad;
//     }

//     // private TeleporterCapability getData() {
//     //     return TeleporterCapability.get(_overworld);
//     // }

//     // private void markDirty() {
//     //     getData().setDirty();
//     // }

//     public long getId() {
//         return _id;
//     }

//     public Direction getSide() {
//         return _state.getSide();
//     }

//     // public LinkStatus setFrequency(long newFrequency) {
//     // var oldFrequency = this._frequency;
//     // if (oldFrequency != newFrequency) {

//     // var newStatus = checkNewFrequencyStatus(newFrequency, this._id);
//     // if (newStatus == LinkStatus.ERROR_FULL) {
//     // logger.error("Error: Teleporter pad: " + getId() + " cannot be linked to
//     // frequency: " + newFrequency
//     // + ", too many pads on this frequency.");
//     // return newStatus;
//     // }
//     // var oldStatus = getLinkStatus(oldFrequency);

//     // if (oldFrequency != 0 && oldStatus == LinkStatus.LINKED) {
//     // var otherPad = getOtherSide();
//     // if (otherPad != null) {
//     // otherPad.updateLink();
//     // }
//     // }

//     // this._frequency = newFrequency;

//     // if (newStatus == LinkStatus.LINKED) {
//     // var otherPad = getOtherSide();
//     // if (otherPad != null) {
//     // otherPad.updateLink();
//     // }
//     // }
//     // this.updateLink();
//     // markDirty();
//     // }
//     // return getLinkStatus(newFrequency);
//     // }

//     public TeleporterSide getOtherSide() {
//         return getData().getTeleporterSidesOnFrequncy(getFrequency()).stream().filter(pad -> pad.getId() != _id)
//                 .findFirst()
//                 .orElse(null);
//     }

//     public long getFrequency() {
//         return _state.getFrequency();
//     }

//     public LinkStatus updateFrequency() {
//         var pad = getPad();
//         if (pad == null) {
//             return LinkStatus.EMPTY;
//         }
//         var data = pad.getTeleporterState();
//         var oldFrequency = this._frequency;
//         var newFrequency = data.getFrequency();
//         logger.info("Teleporter pad: " + getId() + " old frequency: " + oldFrequency + " new frequency: "
//                 + data.getFrequency());

//         if (newFrequency != oldFrequency) {
//             var newStatus = checkNewFrequencyStatus(newFrequency, this._id);
//             if (newStatus == LinkStatus.ERROR_FULL) {
//                 logger.error("Error: Teleporter pad: " + getId() + " cannot be linked to frequency: " + newFrequency
//                         + ", too many pads on this frequency.");
//                 return newStatus;
//             }
//             var oldStatus = getLinkStatus(oldFrequency);
//             if (oldFrequency != 0 && oldStatus == LinkStatus.LINKED) {
//                 var otherPad = getOtherSide();
//                 if (otherPad != null) {
//                     otherPad.updateLink();
//                 }
//             }
//             this._frequency = newFrequency;

//             if (newStatus == LinkStatus.LINKED) {
//                 var otherPad = getOtherSide();
//                 if (otherPad != null) {
//                     otherPad.updateLink();
//                 }
//             }
//             this.updateLink();
//             markDirty();
//         }
//         return getLinkStatus(newFrequency);
//     }

//     public void updateLink() {
//         this.getPad().onTeleporterLinkUpdated(this.getOtherSide());
//     }

//     private LinkStatus getLinkStatus(long frequency) {
//         var pads = getData().getTeleporterSidesOnFrequncy(frequency);
//         // logger.info("Teleporter pad: " + getId() + " frequency: " + frequency + "
//         // pads: " + pads.size());
//         switch (pads.size()) {
//             case 0:
//                 return LinkStatus.EMPTY;
//             case 1:
//                 return LinkStatus.HALF;
//             default:
//                 return LinkStatus.LINKED;
//         }
//     }

//     public LinkStatus getLinkStatus() {
//         return getLinkStatus(getFrequency());
//     }

//     private LinkStatus checkNewFrequencyStatus(long frequency, long padId) {
//         if (frequency == 0) {
//             return LinkStatus.EMPTY;
//         }
//         var pads = getData().getTeleporterSidesOnFrequncy(frequency);
//         if (pads.stream().anyMatch(pad -> pad.getId() == padId)) {
//             return getLinkStatus(frequency);
//         }
//         switch (pads.size()) {
//             case 0:
//                 return LinkStatus.HALF;
//             case 1:
//                 return LinkStatus.LINKED;
//             default:
//                 return LinkStatus.ERROR_FULL;
//         }
//     }

//     public String getDimensionId() {
//         return _state.getDimensionId();
//     }

//     public BlockPos getPosition() {
//         return _state.getPosition();
//     }

//     public ResourceLocation createDimensionLocation() {
//         return new ResourceLocation(getDimensionId());
//     }

//     public ResourceKey<Level> createDimensionKey() {
//         return ResourceKey.create(Registries.DIMENSION, createDimensionLocation());
//     }

//     public CompoundTag serializeNBT() {
//         CompoundTag tag = new CompoundTag();
//         // tag.putLong("id", _id);
//         // tag.putLong("frequency", _frequency);
//         // tag.putString("dimension", _dimensionId);
//         // tag.putIntArray("position", new int[] { _position.getX(), _position.getY(),
//         // _position.getZ() });
//         return tag;
//     }

//     public void deserializeNBT(CompoundTag tag) {
//         // _id = tag.getLong("id");
//         // _frequency = tag.getLong("frequency");
//         // _dimensionId = tag.getString("dimension");
//         // int[] posArray = tag.getIntArray("position");
//         // if (posArray.length == 3) {
//         // _position = new BlockPos(posArray[0], posArray[1], posArray[2]);
//         // } else {
//         // throw new IllegalArgumentException("Invalid position array length: " +
//         // posArray.length);
//         // }
//     }

// }