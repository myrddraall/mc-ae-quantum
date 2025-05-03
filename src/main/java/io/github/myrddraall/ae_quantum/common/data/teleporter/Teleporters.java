package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.server.level.ServerLevel;

public class Teleporters {
    public static Teleporters _instance;

    public static Teleporters get(ServerLevel overworld) {
        if (_instance == null) {
            _instance = new Teleporters(overworld);
        }
        return _instance;
    }

    private final Map<Long, TeleporterLink> _teleporterFrequencies = new HashMap<>();
    private final ServerLevel _overworld;

    private Teleporters(ServerLevel overworld) {
        _overworld = overworld;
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
}
