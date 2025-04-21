package io.github.myrddraall.ae_quantum.server.data.TeleporterPads;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.myrddraall.ae_quantum.common.data.TeleporterPads.ITeleporterPad;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class TeleporterPadData extends SavedData {
    private static final Logger logger = LoggerFactory.getLogger(TeleporterPadData.class);
    private static final String DATA_NAME = "teleporter_pad_data";

    public static TeleporterPadData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                (tag) -> TeleporterPadData.load(level, tag),
                () -> new TeleporterPadData(level),
                DATA_NAME);
    }

    @Override
    public CompoundTag save(@Nonnull CompoundTag tag) {
        for (Map.Entry<Long, TeleporterPad> entry : _teleporterPads.entrySet()) {
            tag.put(entry.getKey().toString(), entry.getValue().serializeNBT());
            logger.info("Saving teleporter pad with ID: " + entry.getKey() + " and frequency: " + entry.getValue().getFrequency());
        }
        return tag;
    }

    public static TeleporterPadData load(ServerLevel level, CompoundTag tag) {

        TeleporterPadData data = new TeleporterPadData(level);
        for (String key : tag.getAllKeys()) {
            TeleporterPad pad = new TeleporterPad(level, tag.getCompound(key));
            data._teleporterPads.put(pad.getId(), pad);
            logger.info("Loaded teleporter pad with ID: " + pad.getId() + " and frequency: " + pad.getFrequency());
        }
        return data;
    }

    private final ServerLevel _level;
    private final Map<Long, TeleporterPad> _teleporterPads = new HashMap<>();

    public TeleporterPadData(ServerLevel level) {
        super();
        this._level = level;
    }

    public ServerLevel getLevel() {
        return _level;
    }

    public TeleporterPad padPlaced(ITeleporterPad pad) {
        TeleporterPad teleporterPad = new TeleporterPad(_level, pad);
        _teleporterPads.put(teleporterPad.getId(), teleporterPad);
        setDirty();
        return teleporterPad;
    }

    public void padRemoved(long id) {
        _teleporterPads.remove(id);
        setDirty();
    }

    public TeleporterPad getTeleporterPad(long id) {
        return _teleporterPads.get(id);
    }

}
