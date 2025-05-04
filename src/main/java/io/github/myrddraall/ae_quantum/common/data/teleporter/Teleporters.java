package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.HashMap;
import java.util.Map;

import appeng.api.parts.IPartHost;
import io.github.myrddraall.ae_quantum.AEQMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class Teleporters {
    public static Teleporters _instance;

    public static Teleporters get(ServerLevel overworld) {
        if (_instance == null) {
            _instance = new Teleporters(overworld);
        }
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

    private final Map<Long, TeleporterLink> _teleporterFrequencies = new HashMap<>();
    private final ServerLevel _overworld;

    private Teleporters(ServerLevel overworld) {
        _overworld = overworld;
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
        for (var link : _teleporterFrequencies.values()) {
            updateCooldowns(link);
            scan(link);
        }
    }

    private void updateCooldowns(TeleporterLink link) {
        var stateA = link.getStateA();
        if (stateA != null && stateA.isOnCooldown()) {
            stateA.setCooldown(stateA.getCooldown() - 1);
        }
        var stateB = link.getStateB();
        if (stateB != null && stateB.isOnCooldown()) {
            stateB.setCooldown(stateB.getCooldown() - 1);
        }
    }

    private void scan(TeleporterLink link) {
        var stateA = link.getStateA();
        var stateB = link.getStateB();
        if (link.isLinked() && stateA != null && stateB != null) {
            var foundA = false;
            var foundB = false;
            if (stateA.canScan() && stateB.canScan()) {
                if (stateA.isReadyToScan() && stateB.isReadyToScan()) {
                    if (stateA.scan(this)) {
                        foundA = true;
                    }
                    if (stateB.scan(this)) {
                        foundB = true;
                    }
                    stateA.setCooldown(stateA.getCooldownMax());
                    stateB.setCooldown(stateB.getCooldownMax());
                }
            } else if (stateA.canScan()) {
                if (stateA.isReadyToScan()) {
                    if (stateA.scan(this)) {
                        foundA = true;
                    }
                    stateA.setCooldown(stateA.getCooldownMax());
                }
            } else if (stateB.canScan()) {
                if (stateB.isReadyToScan()) {
                    if (stateB.scan(this)) {
                        foundB = true;
                    }
                    stateB.setCooldown(stateB.getCooldownMax());
                }
            }

            if (foundA && foundB) {
                AEQMod.logger.info("Teleporters found both: {} {}", stateA.getId(), stateB.getId());
                if (stateA.canSendSpace() && stateA.canRecieveSpace() && stateB.canSendSpace()
                        && stateB.canRecieveSpace()) {
                    swapSpace(link);
                } else if (stateA.canSendEntity() && stateB.canRecieveEntity() && stateB.canSendEntity()
                        && stateA.canRecieveEntity()) {
                    swapEntities(link);
                } else if (stateA.canSendEntity() && stateB.canRecieveEntity()) {
                    sendEntitiesToSideB(link);
                } else if (stateB.canSendEntity() && stateA.canRecieveEntity()) {
                    sendEntitiesToSideA(link);
                }

            } else if (foundA) {
                if (stateA.canSendSpace() && stateA.canRecieveSpace() && stateB.canSendSpace()
                        && stateB.canRecieveSpace()) {
                    swapSpace(link);
                } else if (stateA.canSendEntity() && stateB.canRecieveEntity()) {
                    sendEntitiesToSideB(link);
                }
            } else if (foundB) {
                if (stateA.canSendSpace() && stateA.canRecieveSpace() && stateB.canSendSpace()
                        && stateB.canRecieveSpace()) {
                    swapSpace(link);
                } else if (stateB.canSendEntity() && stateA.canRecieveEntity()) {
                    sendEntitiesToSideA(link);
                }
            }

        }
    }

    private void swapSpace(TeleporterLink link) {
        AEQMod.logger.info("Teleporters swap space: {} {}", link.getStateA().getId(), link.getStateB().getId());
    }

    private void swapEntities(TeleporterLink link) {
        AEQMod.logger.info("Teleporters swap entities: {} {}", link.getStateA().getId(), link.getStateB().getId());
    }

    private void sendEntitiesToSideA(TeleporterLink link) {
        AEQMod.logger.info("Teleporters send entities to side A: {} {}", link.getStateA().getId(), link.getStateB().getId());
    }

    private void sendEntitiesToSideB(TeleporterLink link) {
        AEQMod.logger.info("Teleporters send entities to side B: {} {}", link.getStateA().getId(), link.getStateB().getId());
    }

}
