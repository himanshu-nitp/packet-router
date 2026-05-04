package com.example.router.dequeuestrategy;

import com.example.router.model.Packet;

import java.util.Deque;
import java.util.Map;
import java.util.NavigableMap;

public class RemoveHighestPriority implements DequeueStrategy{

    /*
    * strategy to return the high priority key
    */
    @Override
    public Integer pop(NavigableMap<Integer, Deque<Packet>> queues) {
        if (queues.isEmpty()) {
            return null;
        }
        return queues.firstKey();
    }
}
