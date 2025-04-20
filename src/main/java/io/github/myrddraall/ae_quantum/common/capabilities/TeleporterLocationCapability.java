package io.github.myrddraall.ae_quantum.common.capabilities;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import appeng.spatial.CachedPlane;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.INBTSerializable;

public class TeleporterLocationCapability implements INBTSerializable<CompoundTag> {

    public static final Capability<TeleporterLocationCapability> INSTANCE = CapabilityManager
            .get(new CapabilityToken<>() {
            });

    public final ServerLevel overworld;
    private final List<TeleporterLocation> locations = new ArrayList<>();

    public TeleporterLocationCapability(ServerLevel overworld) {
        this.overworld = overworld;
    }

    public List<TeleporterLocation> getLocations() {
        return Collections.unmodifiableList(locations);
    }

    public TeleporterLocation getLocation(long id) {
        return locations.stream().filter(location -> location.teleporterId == id).findFirst().orElse(null);
    }

    public boolean hasLocation(long id) {
        return locations.stream().anyMatch(location -> location.teleporterId == id);
    }

    public boolean addLocation(TeleporterLocation location) {
        var freqLocs = getLocationsByFrequency(location.frequency);
        if (freqLocs.size() >= 2) {
            return false;
        }
        this.locations.add(location);

        return true;
    }

    public boolean removeLocation(long id) {
        TeleporterLocation location = getLocation(id);
        if (location != null) {
            this.locations.remove(location);
            return true;
        }
        return false;
    }

    public List<TeleporterLocation> getLocationsByFrequency(long frequency) {
        return locations.stream()
                .filter(location -> location.frequency == frequency)
                .toList();
    }

    private List<TeleporterLocation> getPairByFrequency(long frequency) {
        var tls = getLocationsByFrequency(frequency);
        if (tls.size() != 2) {
            return null;
        }
        return tls;
    }

    public void swap(long frequency, int radius) {
        swapBlocks(frequency, radius);
        swapEntities(frequency, radius);
    }

    public void swapBlocks(long frequency, int radius) {
        TeleporterRect rectA = createTeleporterRect(frequency, 0, radius);
        TeleporterRect rectB = createTeleporterRect(frequency, 1, radius);
        if (rectA == null || rectB == null) {
            return;
        }

        try {
            Method swap = CachedPlane.class.getDeclaredMethod("swap", CachedPlane.class);
            swap.setAccessible(true);
            var planeA = rectA.toCachedPlane();
            var planeB = rectB.toCachedPlane();
            swap.invoke(planeA, planeB);

        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public void swapEntities(long frequency, int radius) {
        TeleporterRect rectA = createTeleporterRect(frequency, 0, radius);
        TeleporterRect rectB = createTeleporterRect(frequency, 1, radius);
        if (rectA == null || rectB == null) {
            return;
        }

    }

        // Force-loads entity-chunks that are not currently loaded and returns the chunks
    // that we loaded explicitly (to allow unloading them)
    private LongSet loadEntityChunksSynchronously(ServerLevel level, AABB box) {
        var minChunk = new ChunkPos(new BlockPos((int) box.minX, 0, (int) box.minZ));
        var maxChunk = new ChunkPos(new BlockPos((int) Math.ceil(box.maxX), 0, (int) Math.ceil(box.maxZ)));

        var chunksLoaded = new LongOpenHashSet();
        // var entityManager = level.entityManager;
        // ChunkPos.rangeClosed(minChunk, maxChunk).forEach(chunkPos -> {
        //     var status = entityManager.chunkVisibility.get(chunkPos.toLong());
        //     if (!status.isAccessible()) {
        //         chunksLoaded.add(chunkPos.toLong());
        //         entityManager.updateChunkStatus(chunkPos, Visibility.TRACKED);
        //     }
        // });
        // if (!chunksLoaded.isEmpty()) {
        //     entityManager.permanentStorage.flush(false);
        //     entityManager.tick();
        // }
        return chunksLoaded;
    }

    // Marks chunks previously loaded by loadEntityChunksSynchronously as unloadable
    private static void unloadEntityChunks(ServerLevel srcLevel, LongSet loadedSrcChunks) {
        // loadedSrcChunks.forEach(chunkPos -> {
        //     srcLevel.entityManager.updateChunkStatus(new ChunkPos(chunkPos), Visibility.HIDDEN);
        // });
    }

    private TeleporterRect createTeleporterRect(long frequency, int side, int radius) {
        var tls = getPairByFrequency(frequency);
        if (tls == null) {
            return null;
        }
        TeleporterLocation loc = tls.get(side);
        TeleporterRect rect = new TeleporterRect();
        rect.level = overworld.getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, new ResourceLocation(loc.dimension)));

        var center = loc.position.relative(loc.side, radius);
        radius--;
        rect.X1 = center.getX() - radius;
        rect.Y1 = center.getY() - radius;
        rect.Z1 = center.getZ() - radius;
        rect.X2 = center.getX() + radius;
        rect.Y2 = center.getY() + radius;
        rect.Z2 = center.getZ() + radius;

        return rect;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("size", this.locations.size());
        for (int i = 0; i < this.locations.size(); i++) {
            TeleporterLocation location = this.locations.get(i);
            CompoundTag locationTag = location.serializeNBT();
            tag.put("location_" + i, locationTag);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.locations.clear();
        int size = nbt.getInt("size");
        for (int i = 0; i < size; i++) {
            TeleporterLocation location = new TeleporterLocation(nbt.getCompound("location_" + i));
            this.locations.add(location);
        }

    }

    private class TeleporterRect {
        public int X1;
        public int Y1;
        public int Z1;
        public int X2;
        public int Y2;
        public int Z2;
        public ServerLevel level;

        public AABB toAABB() {
            return new AABB(X1, Y1, Z1, X2, Y2, Z2);
        }

        public CachedPlane toCachedPlane() {
            return new CachedPlane(level, X1, Y1, Z1, X2, Y2, Z2);
        }

    }
}