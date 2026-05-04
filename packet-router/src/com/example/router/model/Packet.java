package com.example.router.model;

/*
* Basic Packet definition
*/
public abstract class Packet {
    private final PacketSize size;
    private final String payload;
    private final long arrivalTime = System.nanoTime();

    public Packet(PacketSize size, String payload) {
        this.size = size;
        this.payload = payload;
    }

    public PacketSize getSize() {
        return size;
    }

    public String getPayload() {
        return payload;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public abstract String getType(); // or behavior like process()
    public abstract int getPriority(PacketSize size);


    @Override
    public String toString() {
        return "Packet{" + getType() + ", " + size + ", " + payload + "}";
    }
}
