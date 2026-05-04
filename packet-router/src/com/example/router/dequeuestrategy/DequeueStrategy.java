package com.example.router.dequeuestrategy;

import com.example.router.model.Packet;

import java.util.Deque;
import java.util.NavigableMap;

public interface DequeueStrategy {
    Integer pop(NavigableMap<Integer, Deque<Packet>> queues);
}
