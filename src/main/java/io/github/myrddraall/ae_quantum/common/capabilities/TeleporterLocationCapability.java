package io.github.myrddraall.ae_quantum.common.capabilities;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import appeng.spatial.CachedPlane;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.entity.Visibility;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.ITeleporter;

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

    @SuppressWarnings("unchecked")
    public void swap(long frequency, int radius) {
        TeleporterRect rectA = createTeleporterRect(frequency, 0, radius);
        TeleporterRect rectB = createTeleporterRect(frequency, 1, radius);
        if (rectA == null || rectB == null) {
            return;
        }
        var planeA = rectA.toCachedPlane();
        var planeB = rectB.toCachedPlane();

        try {
            Method swap = CachedPlane.class.getDeclaredMethod("swap", CachedPlane.class);
            swap.setAccessible(true);
            swap.invoke(planeA, planeB);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }

        var srcBox = rectA.toAABB();
        var destBox = rectB.toAABB();

        var loadedSrcChunks = loadEntityChunksSynchronously(rectA.level, rectA.toAABB());
        var loadedDestChunks = loadEntityChunksSynchronously(rectB.level, rectB.toAABB());
        try {
            var srcEntities = rectA.level.getEntitiesOfClass(Entity.class, srcBox);
            var dstEntities = rectB.level.getEntitiesOfClass(Entity.class, destBox);
            for (Entity e : dstEntities) {
                teleportEntity(e, rectB, rectA);
            }
            for (Entity e : srcEntities) {
                teleportEntity(e, rectA, rectB);
            }
        } finally {
            unloadEntityChunks(rectA.level, loadedSrcChunks);
            unloadEntityChunks(rectB.level, loadedDestChunks);
        }

        try {
            Method getUpdates = CachedPlane.class.getDeclaredMethod("getUpdates");
            getUpdates.setAccessible(true);
            var positions = (List<BlockPos>) getUpdates.invoke(planeB);
            for (BlockPos pos : positions) {
                rectA.level.updateNeighborsAt(pos, Blocks.AIR);
            }
            positions = (List<BlockPos>) getUpdates.invoke(planeA);
            for (BlockPos pos : positions) {
                rectB.level.updateNeighborsAt(pos, Blocks.AIR);
            }
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }

        swapBlocks(frequency, radius);
        swapEntities(frequency, radius);
    }

    public void swapBlocks(long frequency, int radius) {

    }

    public void swapEntities(long frequency, int radius) {
        TeleporterRect rectA = createTeleporterRect(frequency, 0, radius);
        TeleporterRect rectB = createTeleporterRect(frequency, 1, radius);
        if (rectA == null || rectB == null) {
            return;
        }

    }

    public Entity teleportEntity(Entity entity, TeleporterRect srcRect, TeleporterRect dstRect) {
        var srcLevel = srcRect.level;
        var dstLevel = dstRect.level;

        var srcbox = srcRect.toAABB();
        var dstbox = dstRect.toAABB();
        // var srcPos = entity.blockPosition();

        var relativeEntitiyX = entity.getX() - srcbox.minX;
        var relativeEntitiyY = entity.getY() - srcbox.minY;
        var relativeEntitiyZ = entity.getZ() - srcbox.minZ;

        var relativeEntityDestX = dstbox.minX + relativeEntitiyX;
        var relativeEntityDestY = dstbox.minY + relativeEntitiyY;
        var relativeEntityDestZ = dstbox.minZ + relativeEntitiyZ;

        if (srcLevel == dstLevel) {
            dstLevel.getChunkSource().getChunk(Mth.floor(relativeEntityDestX) >> 4, Mth.floor(relativeEntityDestZ) >> 4,
                    ChunkStatus.FULL, true);
            entity.teleportTo(relativeEntityDestX, relativeEntityDestY, relativeEntityDestZ);
            return entity;
        }

        // Are we riding something? Teleport it instead.
        if (entity.isPassenger()) {
            return this.teleportEntity(entity.getVehicle(), srcRect, dstRect);
        }

        // Is something riding us? Handle it first.
        final List<Entity> passengers = entity.getPassengers();
        final List<Entity> passengersOnOtherSide = new ArrayList<>(passengers.size());
        for (Entity passenger : passengers) {
            passenger.stopRiding();
            passengersOnOtherSide.add(this.teleportEntity(passenger, srcRect, dstRect));
        }
        // We keep track of all so we can remount them on the other side.

        // load the chunk!
        dstLevel.getChunkSource().getChunk(Mth.floor(relativeEntityDestX) >> 4, Mth.floor(relativeEntityDestZ) >> 4,
                ChunkStatus.FULL, true);

        PortalInfo portalInfo = new PortalInfo(new Vec3(relativeEntityDestX, relativeEntityDestY, relativeEntityDestZ),
                Vec3.ZERO, entity.getYRot(),
                entity.getXRot());

        entity = entity.changeDimension(dstLevel, new ITeleporter() {
            @Override
            public Entity placeEntity(Entity entity, ServerLevel currentLevel, ServerLevel destLevel, float yaw,
                    Function<Boolean, Entity> repositionEntity) {
                return repositionEntity.apply(false);
            }

            @Override
            public PortalInfo getPortalInfo(Entity entity, ServerLevel destLevel,
                    Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return portalInfo;
            }
        });

        if (entity != null && !passengersOnOtherSide.isEmpty()) {
            for (Entity passanger : passengersOnOtherSide) {
                passanger.startRiding(entity, true);
            }
        }

        return entity;
    }

    // Force-loads entity-chunks that are not currently loaded and returns the
    // chunks
    // that we loaded explicitly (to allow unloading them)
    private LongSet loadEntityChunksSynchronously(ServerLevel level, AABB box) {
        var minChunk = new ChunkPos(new BlockPos((int) box.minX, 0, (int) box.minZ));
        var maxChunk = new ChunkPos(new BlockPos((int) Math.ceil(box.maxX), 0, (int) Math.ceil(box.maxZ)));

        var chunksLoaded = new LongOpenHashSet();
        var entityManager = level.entityManager;

        ChunkPos.rangeClosed(minChunk, maxChunk).forEach(chunkPos -> {
            var status = entityManager.chunkVisibility.get(chunkPos.toLong());
            if (!status.isAccessible()) {
                chunksLoaded.add(chunkPos.toLong());
                entityManager.updateChunkStatus(chunkPos, Visibility.TRACKED);
            }
        });
        if (!chunksLoaded.isEmpty()) {
            entityManager.permanentStorage.flush(false);
            entityManager.tick();
        }
        return chunksLoaded;
    }

    // Marks chunks previously loaded by loadEntityChunksSynchronously as unloadable
    private static void unloadEntityChunks(ServerLevel srcLevel, LongSet loadedSrcChunks) {
        loadedSrcChunks.forEach(chunkPos -> {
            srcLevel.entityManager.updateChunkStatus(new ChunkPos(chunkPos), Visibility.HIDDEN);
        });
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