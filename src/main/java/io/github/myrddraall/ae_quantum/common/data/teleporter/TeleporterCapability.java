package io.github.myrddraall.ae_quantum.common.data.teleporter;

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

public class TeleporterCapability extends SavedData {
    private static final Logger logger = LoggerFactory.getLogger(TeleporterCapability.class);
    private static final String DATA_NAME = "teleporter_side_data";

    public static TeleporterCapability get(ServerLevel overworld) {
        if (overworld == null) {
            throw new IllegalArgumentException("Overworld cannot be null");
        }
        if (overworld.dimension() != Level.OVERWORLD) {
            throw new IllegalArgumentException("Overworld must be the overworld dimension");
        }
        return overworld.getDataStorage().computeIfAbsent(
                (tag) -> TeleporterCapability.load(overworld, tag),
                () -> new TeleporterCapability(overworld),
                DATA_NAME);
    }

    @Override
    public CompoundTag save(@Nonnull CompoundTag tag) {
        // for (Map.Entry<Long, TeleporterSide> entry : _teleporterSides.entrySet()) {
        // tag.put(entry.getKey().toString(), entry.getValue().serializeNBT());
        // logger.info("Saving teleporter side with ID: " + entry.getKey() + " and
        // frequency: "
        // + entry.getValue().getFrequency());
        // }
        return tag;
    }

    public static TeleporterCapability load(ServerLevel level, CompoundTag tag) {
        TeleporterCapability data = new TeleporterCapability(level);
        // for (String key : tag.getAllKeys()) {
        // TeleporterSide pad = new TeleporterSide(level, tag.getCompound(key));
        // data._teleporterSides.put(pad.getId(), pad);
        // logger.info("Loaded teleporter side with ID: " + pad.getId() + " and
        // frequency: " + pad.getFrequency());
        // }
        return data;
    }

    private final ServerLevel _level;
    private final Map<Long, TeleporterSide> _teleporterSides = new HashMap<>();

    public TeleporterCapability(ServerLevel level) {
        super();
        this._level = level;
    }

    public TeleporterSide getTeleporterPad(long id) {
        return _teleporterSides.get(id);
    }

    public TeleporterPair getPair(TeleporterSide sender){
        if (sender == null) {
            return null;
        }
        TeleporterSide reciever = sender.getOtherSide();
        return new TeleporterPair(sender, reciever);
    }

    public TeleporterSide onConnected(ITeleporterPad pad) {
        logger.info("Connected teleporter pad with ID: " + pad.getTeleporterId());

        TeleporterSide teleporterSide = _teleporterSides.get(pad.getTeleporterId());
        if (teleporterSide == null) {
            logger.info("Creating new teleporter... ");
            teleporterSide = new TeleporterSide(_level, pad);
            _teleporterSides.put(teleporterSide.getId(), teleporterSide);
            logger.info("Teleporter side with ID: " + teleporterSide.getId() + " created and added to the capability.");
            setDirty();
        } else {
            teleporterSide.updateFrom(pad);
            logger.info("Teleporter side with ID: " + teleporterSide.getId() + " updated in the capability.");
        }
        return teleporterSide;
    }

    public void onDisconnected(long padId) {
        TeleporterSide teleporterSide = _teleporterSides.get(padId);
        if (teleporterSide != null) {
            _teleporterSides.remove(padId);
            logger.info("Teleporter side with ID: " + padId + " removed from the capability.");
            setDirty();
        }
    }

    public void removeFromWorld(long padId) {
        onDisconnected(padId);
    }

    public List<TeleporterSide> getTeleporterSidesOnFrequncy(long frequency) {
        return frequency == 0 ? List.of()
                : _teleporterSides.values().stream()
                        .filter(side -> side.getFrequency() == frequency)
                        .toList();
    }

}
