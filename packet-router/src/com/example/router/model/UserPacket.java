package com.example.router.model;

public class UserPacket extends Packet {


    public UserPacket(PacketSize size, String payload) {
        super(size, payload);
    }

    @Override
    public String getType() {
        return "USER";
    }

    @Override
    public int getPriority(PacketSize size) {
        if (size == PacketSize.LARGE) return 2;
        return 3;
    }
}
