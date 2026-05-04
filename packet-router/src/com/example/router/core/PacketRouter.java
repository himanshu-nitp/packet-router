package com.example.router.core;

import com.example.router.model.Packet;

public interface PacketRouter {
    boolean nonBlockingEnqueue(Packet packet);
    Packet blockingDequeue() throws InterruptedException;
    Packet nonBlockingDequeue();
}
