package io.github.myrddraall.ae_quantum.common.data.teleporter;

public class TeleporterPair {
    private final TeleporterSide _sender;
    private final TeleporterSide _reciever;

    public TeleporterPair(TeleporterSide sender, TeleporterSide reciever) {
        _sender = sender;
        _reciever = reciever;
    }

    public TeleporterSide getSender() {
        return _sender;
    }

    public TeleporterSide getReciever() {
        return _reciever;
    }
    
}
