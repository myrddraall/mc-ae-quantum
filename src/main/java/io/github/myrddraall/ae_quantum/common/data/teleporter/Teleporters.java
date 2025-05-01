package io.github.myrddraall.ae_quantum.common.data.teleporter;

import java.util.HashMap;
import java.util.Map;

public class Teleporters {
    private final Map<Long, TeleporterLink> _teleporterFrequencies = new HashMap<>();

    public LinkStatus connect(TeleporterState state) {
        var frequency = state.getFrequency();
        var link = getLink(frequency);
        if (link == null) {
            link = new TeleporterLink(frequency, state, null);
        } else if (link.isLinked()) {
            return LinkStatus.ERROR_FULL;
        } else if (link.getStateA() == null) {
            link = new TeleporterLink(frequency, state, link.getStateB());
        } else if (link.getStateB() == null) {
            link = new TeleporterLink(frequency, link.getStateA(), state);
        }
        _teleporterFrequencies.put(frequency, link);
        notifyLinkConnected();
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
                notifyLinkDisconnected();
            }
        }
    }

    public TeleporterLink getLink(long frequency) {
        return _teleporterFrequencies.get(frequency);
    }

    public LinkStatus getLinkStatus(long frequency) {
        var link = getLink(frequency);
        return link == null ? LinkStatus.EMPTY : link.getLinkStatus();
    }

    public boolean isLinked(long frequency) {
        return getLinkStatus(frequency) == LinkStatus.LINKED;
    }

    private void notifyLinkConnected() {

    }

    private void notifyLinkDisconnected() {

    }
}
