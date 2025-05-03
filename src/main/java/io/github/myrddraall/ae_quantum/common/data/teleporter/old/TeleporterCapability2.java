// package io.github.myrddraall.ae_quantum.common.data.teleporter.old;

// import java.util.Date;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;

// import javax.annotation.Nonnull;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

// import appeng.core.definitions.AEItems;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.nbt.Tag;
// import net.minecraft.server.level.ServerLevel;
// import net.minecraft.world.item.ItemStack;
// import net.minecraft.world.level.Level;
// import net.minecraft.world.level.saveddata.SavedData;

// public class TeleporterCapability2 extends SavedData {
//     public static final String SIGNULARITY_FREQUENCY = "freq";
//     private static final Logger logger = LoggerFactory.getLogger(TeleporterCapability2.class);
//     private static final String DATA_NAME = "teleporter_side_data";

//     // public static TeleporterCapability2 get(ServerLevel overworld) {
//     //     if (overworld == null) {
//     //         throw new IllegalArgumentException("Overworld cannot be null");
//     //     }
//     //     if (overworld.dimension() != Level.OVERWORLD) {
//     //         throw new IllegalArgumentException("Overworld must be the overworld dimension");
//     //     }
//     //     return overworld.getDataStorage().computeIfAbsent(
//     //             (tag) -> TeleporterCapability.load(overworld, tag),
//     //             () -> new TeleporterCapability(overworld),
//     //             DATA_NAME);
//     // }

//     public static TeleporterCapability2 load(ServerLevel level, CompoundTag tag) {
//         TeleporterCapability2 data = new TeleporterCapability2(level);

//         // for (String key : tag.getAllKeys()) {
//         // TeleporterSide pad = new TeleporterSide(level, tag.getCompound(key));
//         // data._teleporterSides.put(pad.getId(), pad);
//         // logger.info("Loaded teleporter side with ID: " + pad.getId() + " and
//         // frequency: " + pad.getFrequency());
//         // }
//         return data;
//     }

//     public static long frequencyFromSingularity(ItemStack singularity) {
//         if (singularity == null || singularity.isEmpty()
//                 || !AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(singularity)) {
//             return 0;
//         }
//         var tag = singularity.getTag();
//         if (tag == null || !tag.contains(SIGNULARITY_FREQUENCY, Tag.TAG_LONG)) {
//             return 0;
//         }
//         return tag.getLong(SIGNULARITY_FREQUENCY);
//     }

//     private int _seed = 0;

//     public long generateNewId() {
//         return new Date().getTime() * 100 + _seed++ % 100;
//     }

//     private final ServerLevel _level;
//     private final Map<Long, TeleporterSide> _teleporterSides = new HashMap<>();

//     public TeleporterCapability2(ServerLevel level) {
//         super();
//         this._level = level;
//     }

//     public TeleporterSide getTeleporterPad(long id) {
//         return _teleporterSides.get(id);
//     }

//     public TeleporterSide onConnected(ITeleporterPad pad) {
//         logger.info("Connected teleporter pad with ID: " + pad.getTeleporterId());

//         TeleporterSide teleporterSide = _teleporterSides.get(pad.getTeleporterId());
//         if (teleporterSide == null) {
//             logger.info("Creating new teleporter... ");
//             teleporterSide = new TeleporterSide(_level, pad);
//             _teleporterSides.put(teleporterSide.getId(), teleporterSide);
//             logger.info("Teleporter side with ID: " + teleporterSide.getId() + " created and added to the capability.");
//             setDirty();
//         } else {
//             teleporterSide.updateFrom(pad);
//             logger.info("Teleporter side with ID: " + teleporterSide.getId() + " updated in the capability.");
//         }
//         return teleporterSide;
//     }
    
//     public void onDisconnected(long padId) {
//         TeleporterSide teleporterSide = _teleporterSides.get(padId);
//         if (teleporterSide != null) {
//             _teleporterSides.remove(padId);
//             logger.info("Teleporter side with ID: " + padId + " removed from the capability.");
//             setDirty();
//         }
//     }

//     public void removeFromWorld(long padId) {
//         onDisconnected(padId);
//     }

//     public List<TeleporterSide> getTeleporterSidesOnFrequncy(long frequency) {
//         return frequency == 0 ? List.of()
//                 : _teleporterSides.values().stream()
//                         .filter(side -> side.getFrequency() == frequency && side.getId() != 0)
//                         .toList();
//     }

//     @Override
//     public CompoundTag save(@Nonnull CompoundTag tag) {

//         // for (Map.Entry<Long, TeleporterSide> entry : _teleporterSides.entrySet()) {
//         // tag.put(entry.getKey().toString(), entry.getValue().serializeNBT());
//         // logger.info("Saving teleporter side with ID: " + entry.getKey() + " and
//         // frequency: "
//         // + entry.getValue().getFrequency());
//         // }
//         return tag;
//     }

// }
