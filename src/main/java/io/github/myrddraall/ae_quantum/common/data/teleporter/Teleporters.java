package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import appeng.api.parts.IPartHost;
import io.github.myrddraall.ae_quantum.AEQMod;
import io.github.myrddraall.ae_quantum.common.config.Config;
import io.github.myrddraall.ae_quantum.common.data.teleporter.TeleporterLink.LinkMode;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.entity.Visibility;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class Teleporters {
    public static Teleporters _instance;

    public static Teleporters get() {
        return _instance;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (_instance != null) {
                _instance.tick();
            }
        }
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        var lvl = event.getLevel();
        if (lvl instanceof ServerLevel serverLevel) {
            var dim = serverLevel.dimension().location().toString();
            if (dim.equals("minecraft:overworld")) {
                AEQMod.logger.info("Teleporters: Overworld loaded: {}", dim);
                _instance = new Teleporters(serverLevel);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        var lvl = event.getLevel();
        if (lvl instanceof ServerLevel serverLevel) {
            var dim = serverLevel.dimension().location().toString();
            if (dim.equals("minecraft:overworld")) {
                AEQMod.logger.info("Teleporters: Overworld unloaded: {}", dim);
                _instance = null;
            }
        }
    }

    private final Map<Long, TeleporterLink> _teleporterFrequencies = new HashMap<>();
    private final ServerLevel _overworld;

    private Teleporters(ServerLevel overworld) {
        _overworld = overworld;
    }

    public ServerLevel getLevel(TeleporterState state) {
        var dim = state.getDimensionKey();
        if (dim != null) {
            return _overworld.getServer().getLevel(dim);
        }
        return null;
    }

    public BlockEntity getBockEntity(TeleporterState state) {
        var pos = state.getPosition();
        var dim = state.getDimensionKey();
        if (pos != null && dim != null) {
            var level = _overworld.getServer().getLevel(dim);
            if (level != null) {
                return level.getBlockEntity(pos);
            }
        }
        return null;
    }

    @SuppressWarnings("null")
    public ITeleporterEntity getTeleporterEntity(long id) {
        var foundLink = _teleporterFrequencies.values().stream()
                .filter(link -> (link.getStateA() != null && link.getStateA().getId() == id)
                        || (link.getStateB() != null && link.getStateB().getId() == id))
                .findFirst()
                .orElse(null);
        if (foundLink != null) {
            return getTeleporterEntity(
                    foundLink.getStateA() != null && foundLink.getStateA().getId() == id ? foundLink.getStateA()
                            : foundLink.getStateB());
        }
        return null;
    }

    public ITeleporterEntity getTeleporterEntity(TeleporterState state) {
        var block = getBockEntity(state);

        if (block instanceof ITeleporterEntity teleporter) {
            return teleporter;
        }
        if (block instanceof IPartHost partHost) {
            var part = partHost.getPart(state.getSide());
            if (part instanceof ITeleporterEntity teleporter) {
                return teleporter;
            }
        }
        return null;
    }

    public LinkStatus connect(TeleporterState state) {
        var frequency = state.getFrequency();
        var link = getLink(frequency);
        if (link == null) {
            link = new TeleporterLink(frequency, state, null);
        } else if (link.isLinked() && link.getStateA() != state && link.getStateB() != state) {
            AEQMod.logger.warn("Teleporters: Link already exists for frequency {}. Cannot connect {}",
                    frequency, state);
            return LinkStatus.ERROR_FULL;
        } else if (link.getStateA() == null) {
            link = new TeleporterLink(frequency, state, link.getStateB());
        } else if (link.getStateB() == null) {
            link = new TeleporterLink(frequency, link.getStateA(), state);
        }
        _teleporterFrequencies.put(frequency, link);
        notifyLinkConnected(link);
        return link.getLinkStatus();
    }

    public void disconnect(TeleporterState state) {
        var frequency = state.getFrequency();
        var link = getLink(frequency);
        if (link != null) {
            if (link.getStateA() == state) {
                link = new TeleporterLink(frequency, null, link.getStateB());
            } else if (link.getStateB() == state) {
                link = new TeleporterLink(frequency, link.getStateA(), null);
            }
            if (link.getLinkStatus() == LinkStatus.EMPTY) {
                _teleporterFrequencies.remove(frequency);
            } else {
                _teleporterFrequencies.put(frequency, link);
                notifyLinkDisconnected(link, state);
            }
        }
    }

    public TeleporterLink getLink(long frequency) {
        return _teleporterFrequencies.get(frequency);
    }

    public LinkStatus getLinkStatus(long frequency) {
        return getLinkStatus(getLink(frequency));
    }

    public LinkStatus getLinkStatus(TeleporterLink link) {
        return link == null ? LinkStatus.EMPTY : link.getLinkStatus();
    }

    public boolean isLinked(long frequency) {
        return getLinkStatus(frequency) == LinkStatus.LINKED;
    }

    private void notifyLinkConnected(TeleporterLink link) {
        var linkStatus = getLinkStatus(link);
        var stateA = link.getStateA();
        if (stateA != null) {
            stateA.setLinkStatus(linkStatus);
        }
        var stateB = link.getStateB();
        if (stateB != null) {
            stateB.setLinkStatus(linkStatus);
        }
    }

    private void notifyLinkDisconnected(TeleporterLink link, TeleporterState leavingState) {
        var linkStatus = getLinkStatus(link);
        var stateA = link.getStateA();
        if (stateA != null) {
            stateA.setLinkStatus(linkStatus);
        }

        var stateB = link.getStateB();
        if (stateB != null) {
            stateB.setLinkStatus(linkStatus);
        }

        leavingState.setLinkStatus(LinkStatus.EMPTY);

    }

    @SuppressWarnings("null")
    private void tick() {
        // AEQMod.logger.info("Teleporters: tick");
        for (var link : _teleporterFrequencies.values()) {
            updateCooldowns(link);
            scan(link);
        }
    }

    private int calcMaxCooldown(int base, int range, int upgrades) {
        return Math.max(base - (int) ((base * Math.pow(range, 3)) * Config.teleportCooldownReductionPerCard * upgrades),
                1);
    }

    private void updateCooldown(TeleporterState state, int base, int range, int upgrades) {
        var cooldownMax = Math.max(state.getCooldownMax(), 1);
        var cdMax = calcMaxCooldown(base, range, upgrades);
        if (cdMax != cooldownMax) {
            var newCooldown = (int) Math.min(((double) state.getCooldown() / (double) cooldownMax) * (double) cdMax,
                    cdMax);
            state.setCooldownMax(cdMax);
            state.setCooldown(newCooldown);
        }
    }

    @SuppressWarnings("null")
    private void updateCooldowns(TeleporterLink link) {
        var linkMode = link.getLinkMode();
        var stateA = link.getStateA();
        var stateB = link.getStateB();

        if (linkMode == LinkMode.NONE) {
            if (stateA != null) {
                stateA.setCooldown(0);
                stateA.setCooldownMax(1);
                stateA.setScanCooldownMax(0);
            }
            if (stateB != null) {
                stateB.setCooldown(0);
                stateB.setCooldownMax(1);
                stateB.setScanCooldownMax(0);
            }
            return;
        }

        if (stateA != null) {
            stateA.setScanCooldownMax(calcMaxCooldown(Config.teleportScanCooldown,
                    stateA.getRange(), stateA.getCooldownUpgrades()));
        }
        if (stateB != null) {
            stateB.setScanCooldownMax(calcMaxCooldown(Config.teleportScanCooldown,
                    stateB.getRange(), stateB.getCooldownUpgrades()));
        }

        switch (linkMode) {
            case ENTITY_ONEWAY_TO_A:
                if (stateA != null) {
                    updateCooldown(stateA, Config.teleportSendEntityCooldown, stateB.getRange(),
                            stateA.getCooldownUpgrades());
                }
                if (stateB != null) {
                    updateCooldown(stateB, Config.teleportRecieveEntityCooldown, stateB.getRange(),
                            stateB.getCooldownUpgrades());
                }
                break;
            case ENTITY_ONEWAY_TO_B:
                if (stateA != null) {
                    updateCooldown(stateA, Config.teleportSendEntityCooldown, stateA.getRange(),
                            stateA.getCooldownUpgrades());
                }
                if (stateB != null) {
                    updateCooldown(stateB, Config.teleportRecieveEntityCooldown, stateA.getRange(),
                            stateB.getCooldownUpgrades());
                }
                break;
            case ENTITY_TWOWAY:
                if (stateA != null) {
                    updateCooldown(stateA,
                            Config.teleportSendEntityCooldown,
                            stateA.getRange(),
                            stateA.getCooldownUpgrades());
                }
                if (stateB != null) {
                    updateCooldown(stateB,
                            Config.teleportSendEntityCooldown,
                            stateB.getRange(),
                            stateB.getCooldownUpgrades());
                }
                break;
            case SPATIAL_TWOWAY:
                if (stateA != null && stateB != null) {
                    var range = Math.min(stateA.getRange(), stateB.getRange());
                    updateCooldown(stateA, Config.teleportSpatialCooldown, range, stateA.getCooldownUpgrades());
                    updateCooldown(stateB, Config.teleportSpatialCooldown, range, stateB.getCooldownUpgrades());
                }
                break;
            default:
                break;

        }

        if (stateA != null) {
            if (stateA.isOnCooldown()) {
                stateA.setCooldown(stateA.getCooldown() - 1);
            }
        }
        if (stateB != null) {
            if (stateB.isOnCooldown()) {
                stateB.setCooldown(stateB.getCooldown() - 1);
            }
        }
    }

    private void scan(TeleporterLink link) {
        var stateA = link.getStateA();
        var stateB = link.getStateB();
        var linkMode = link.getLinkMode();

        if (linkMode != LinkMode.NONE && stateA != null && stateB != null) {
            if (!link.hasSufficientEnergyForOperation()) {
                return;
            }
            switch (linkMode) {
                case ENTITY_ONEWAY_TO_A:
                    if (stateB.isReadyToScan() && stateA.isReadyToRecieve()) {
                        var foundB = stateB.scan(this);
                        if (!foundB.isEmpty()) {
                            sendEntitiesToSideA(link, foundB);
                        }
                    }
                    break;
                case ENTITY_ONEWAY_TO_B:
                    if (stateA.isReadyToScan() && stateB.isReadyToRecieve()) {
                        var foundA = stateA.scan(this);
                        if (!foundA.isEmpty()) {
                            sendEntitiesToSideB(link, foundA);
                        }
                    }
                    break;
                case ENTITY_TWOWAY:
                    if (stateA.isReadyToScan() && stateB.isReadyToScan() && stateA.isReadyToRecieve()
                            && stateB.isReadyToRecieve()) {
                        var foundA = stateA.scan(this);
                        var foundB = stateB.scan(this);
                        if (!foundA.isEmpty() || !foundB.isEmpty()) {
                            swapEntities(link, foundA, foundB);
                        }
                    } else if (stateA.isReadyToScan() && stateB.isReadyToRecieve()) {
                        var foundA = stateA.scan(this);
                        if (!foundA.isEmpty()) {
                            sendEntitiesToSideB(link, foundA);
                        }
                    } else if (stateB.isReadyToScan() && stateA.isReadyToRecieve()) {
                        var foundB = stateB.scan(this);
                        if (!foundB.isEmpty()) {
                            sendEntitiesToSideA(link, foundB);
                        }
                    }
                    break;
                case SPATIAL_TWOWAY:
                    if (stateA.isReadyToScan() && stateB.isReadyToScan() && stateA.isReadyToRecieve()
                            && stateB.isReadyToRecieve()) {
                        var foundA = stateA.scan(this);
                        var foundB = stateB.scan(this);
                        if (!foundA.isEmpty() || !foundB.isEmpty()) {
                            swapSpace(link, foundA, foundB);
                        }
                    }
                    break;
                default:
                    break;
            }

        }
        if (stateA != null) {
            stateA.setPendingRedstonePulse(false);
        }

        if (stateB != null) {
            stateB.setPendingRedstonePulse(false);
        }
    }

    private void swapSpace(TeleporterLink link, List<Entity> foundA, List<Entity> foundB) {
        var cost = link.calculateOperationCost();
        AEQMod.logger.info("Teleporters swap space. cost: {}", cost);

    }

    private TeleporterArea maxArea(TeleporterArea a, TeleporterArea b) {
        if (a.getXsize() > b.getXsize()) {
            return a;
        }
        return b;
    }

    @SuppressWarnings("null")
    private void swapEntities(TeleporterLink link, List<Entity> foundA, List<Entity> foundB) {
        var stateA = link.getStateA();
        var stateB = link.getStateB();

        var rectARead = calculateAreaOfEffect(getLevel(stateA), stateA.getPosition(), stateA.getSide(),
                stateA.getRange());
        var rectAWrite = calculateAreaOfEffect(getLevel(stateA), stateA.getPosition(), stateA.getSide(),
                stateB.getRange());

        var rectBRead = calculateAreaOfEffect(getLevel(stateB), stateB.getPosition(), stateB.getSide(),
                stateB.getRange());
        var rectBWrite = calculateAreaOfEffect(getLevel(stateB), stateB.getPosition(), stateB.getSide(),
                stateA.getRange());

        var loadedChunksA = loadEntityChunksSynchronously(rectARead.level, maxArea(rectARead, rectAWrite));
        var loadedChunksB = loadEntityChunksSynchronously(rectBRead.level, maxArea(rectBRead, rectBWrite));

        try {
            for (Entity e : foundA) {
                teleportEntity(e, rectARead, rectBWrite);
            }
            for (Entity e : foundB) {
                teleportEntity(e, rectBRead, rectAWrite);
            }
        } finally {
            unloadEntityChunks(rectARead.level, loadedChunksA);
            unloadEntityChunks(rectBRead.level, loadedChunksB);
        }
        notifyTeleported(link);
    }

    private void sendEntitiesToSideA(TeleporterLink link, List<Entity> foundB) {
        sendEntitiesToSide(link, link.getStateB(), foundB);
        notifyTeleported(link);
    }

    private void sendEntitiesToSideB(TeleporterLink link, List<Entity> foundA) {
        sendEntitiesToSide(link, link.getStateA(), foundA);
        notifyTeleported(link);
    }

    @SuppressWarnings("null")
    private void sendEntitiesToSide(TeleporterLink link, TeleporterState srcSide, List<Entity> found) {
        var dstSide = link.getOtherState(srcSide);

        var srcRect = calculateAreaOfEffect(getLevel(srcSide), srcSide.getPosition(), srcSide.getSide(),
                srcSide.getRange());
        var dstRect = calculateAreaOfEffect(getLevel(dstSide), dstSide.getPosition(), dstSide.getSide(),
                srcSide.getRange());

        var loadedSrcChunks = loadEntityChunksSynchronously(srcRect.level, srcRect);
        var loadedDstChunks = loadEntityChunksSynchronously(dstRect.level, dstRect);

        try {
            for (Entity e : found) {
                teleportEntity(e, srcRect, dstRect);
            }
        } finally {
            unloadEntityChunks(srcRect.level, loadedSrcChunks);
            unloadEntityChunks(dstRect.level, loadedDstChunks);
        }

    }

    @SuppressWarnings("null")
    private void notifyTeleported(TeleporterLink link) {
        var cost = link.calculateOperationCost();
        var linkMode = link.getLinkMode();
        link.getStateA().onTeleported(this, cost[0], linkMode);
        link.getStateB().onTeleported(this, cost[1], linkMode);
    }
    // Util derived from From AE2 source

    public Entity teleportEntity(Entity entity, TeleporterArea srcRect, TeleporterArea dstRect) {
        var srcLevel = srcRect.level;
        var dstLevel = dstRect.level;

        var relativeEntitiyX = (entity.getX() - srcRect.minX) / srcRect.getXsize();
        var relativeEntitiyY = (entity.getY() - srcRect.minY) / srcRect.getYsize();
        var relativeEntitiyZ = (entity.getZ() - srcRect.minZ) / srcRect.getZsize();

        var destX = dstRect.minX + (relativeEntitiyX * dstRect.getXsize());
        var destY = dstRect.minY + (relativeEntitiyY * dstRect.getYsize());
        var destZ = dstRect.minZ + (relativeEntitiyZ * dstRect.getZsize());

        if (srcLevel == dstLevel) {
            dstLevel.getChunkSource().getChunk(Mth.floor(destX) >> 4, Mth.floor(destZ) >> 4,
                    ChunkStatus.FULL, true);
            entity.teleportTo(destX, destY, destZ);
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
        dstLevel.getChunkSource().getChunk(Mth.floor(destX) >> 4, Mth.floor(destZ) >> 4,
                ChunkStatus.FULL, true);

        PortalInfo portalInfo = new PortalInfo(new Vec3(destX, destY, destZ),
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

    public TeleporterArea calculateAreaOfEffect(ServerLevel level, BlockPos padPos, Direction side, int range) {
        AEQMod.logger.debug("Teleporters: calculateAreaOfEffect", padPos, side, range);
        var centerPos = padPos.relative(side, Math.round(range / 2f));
        return calculateAreaOfEffect(level, centerPos, range);
    }

    public TeleporterArea calculateAreaOfEffect(ServerLevel level, BlockPos center, int range) {
        var halfRange = range / 2f;
        var centerX = center.getX() + 0.5f;
        var centerY = center.getY() + 0.5f;
        var centerZ = center.getZ() + 0.5f;

        var minX = centerX - halfRange;
        var minY = centerY - halfRange;
        var minZ = centerZ - halfRange;

        var maxX = centerX + halfRange;
        var maxY = centerY + halfRange;
        var maxZ = centerZ + halfRange;

        return new TeleporterArea(level, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }

}
