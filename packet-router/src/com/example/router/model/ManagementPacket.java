package com.example.router.model;

public class ManagementPacket extends Packet {


    public ManagementPacket(PacketSize size, String payload) {
        super(size, payload);
    }

    @Override
    public String getType() {
        return "MANAGEMENT";
    }

    @Override
    public int getPriority(PacketSize size) {
        if (size == PacketSize.LARGE) return 0;
        return 1;
    }
}
