package io.github.myrddraall.ae_quantum.common.data.TeleporterPads;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class TeleporterPadCapability extends SavedData {
    private static final Logger logger = LoggerFactory.getLogger(TeleporterPadCapability.class);
    private static final String DATA_NAME = "teleporter_pad_data";

    /**
     * Get the TeleporterPadCapability for the given overworld.
     *
     * @param overworld The overworld to get the capability for.
     * @return The TeleporterPadCapability for the given overworld.
     * @throws IllegalArgumentException if overworld is null.
     */
    public static TeleporterPadCapability get(ServerLevel overworld) {
        if (overworld == null) {
            throw new IllegalArgumentException("Overworld cannot be null");
        }
        if (overworld.dimension() != Level.OVERWORLD) {
            throw new IllegalArgumentException("Overworld must be the overworld dimension");
        }
        return overworld.getDataStorage().computeIfAbsent(
                (tag) -> TeleporterPadCapability.load(overworld, tag),
                () -> new TeleporterPadCapability(overworld),
                DATA_NAME);
    }

    @Override
    public CompoundTag save(@Nonnull CompoundTag tag) {
        // for (Map.Entry<Long, TeleporterPad> entry : _teleporterPads.entrySet()) {
        //     tag.put(entry.getKey().toString(), entry.getValue().serializeNBT());
        //     logger.info("Saving teleporter pad with ID: " + entry.getKey() + " and frequency: "
        //             + entry.getValue().getFrequency());
        // }
        return tag;
    }

    public static TeleporterPadCapability load(ServerLevel level, CompoundTag tag) {

        TeleporterPadCapability data = new TeleporterPadCapability(level);
        // for (String key : tag.getAllKeys()) {
        //     TeleporterPad pad = new TeleporterPad(level, tag.getCompound(key));
        //     data._teleporterPads.put(pad.getId(), pad);
        //     logger.info("Loaded teleporter pad with ID: " + pad.getId() + " and frequency: " + pad.getFrequency());
        // }
        return data;
    }

    private final ServerLevel _level;
    private final Map<Long, TeleporterPad> _teleporterPads = new HashMap<>();

    public TeleporterPadCapability(ServerLevel level) {
        super();
        this._level = level;
    }

    public TeleporterPad getTeleporterPad(long id) {
        return _teleporterPads.get(id);
    }

    public TeleporterPad onConnected(ITeleporterPad pad) {
        logger.info("Connected teleporter pad with ID: " + pad.getTeleporterId());

        TeleporterPad teleporterPad = _teleporterPads.get(pad.getTeleporterId());
        if (teleporterPad == null) {
            logger.info("Creating new teleporter... ");
            teleporterPad = new TeleporterPad(_level, pad);
            _teleporterPads.put(teleporterPad.getId(), teleporterPad);
            logger.info("Teleporter pad with ID: " + teleporterPad.getId() + " created and added to the capability.");
            setDirty();
        } else {
            teleporterPad.updateFrom(pad);
            logger.info("Teleporter pad with ID: " + teleporterPad.getId() + " updated in the capability.");
        }
        return teleporterPad;
    }

    public void onDisconnected(long padId) {
        TeleporterPad teleporterPad = _teleporterPads.get(padId);
        if (teleporterPad != null) {
            _teleporterPads.remove(padId);
            logger.info("Teleporter pad with ID: " + padId + " removed from the capability.");
            setDirty();
        }
    }

    public void removeFromWorld(long padId) {
        onDisconnected(padId);
    }

    public List<TeleporterPad> getTeleporterPadsOnFrequncy(long frequency) {
        return frequency == 0 ? List.of() : _teleporterPads.values().stream()
                .filter(pad -> pad.getFrequency() == frequency)
                .toList();
    }

   

}
