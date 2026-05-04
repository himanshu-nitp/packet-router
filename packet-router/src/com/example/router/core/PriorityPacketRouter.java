package com.example.router.core;

import com.example.router.dequeuestrategy.DequeueStrategy;
import com.example.router.model.Packet;
import com.example.router.policy.CapacityPolicy;

import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;


/*
* PriorityPacketRouter contains non blocking enqueue,
* blocking dequeue
*/
public class PriorityPacketRouter implements PacketRouter {

    private final NavigableMap<Integer, Deque<Packet>> queues = new TreeMap<>();
    private final CapacityPolicy capacityPolicy;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final DequeueStrategy dequeueStrategy;
    private int totalSize = 0;

//  To control Global size limit
    private final int maxTotalSize;

    public PriorityPacketRouter(CapacityPolicy capacityPolicy,
                                int maxTotalSize, DequeueStrategy dequeueStrategy) {
        this.capacityPolicy = capacityPolicy;
        this.maxTotalSize = maxTotalSize;
        this.dequeueStrategy = dequeueStrategy;
    }

    /*
    * enqueue if global size limit is not reached
    * enqueue if bucketed queue size limit not reached
    * as enqueued signal to consumer
    *
    */
    public boolean nonBlockingEnqueue(Packet packet) {
        lock.lock();
        try {
            int priority = packet.getPriority(packet.getSize());

            if (totalSize >= maxTotalSize) {
                return false;
            }

            Deque<Packet> queue =
                    queues.computeIfAbsent(priority, t -> new ArrayDeque<>());

            int capacity = capacityPolicy.capacityForPriority(priority);
            if (queue.size() >= capacity) {
                return false;
            }

            queue.addLast(packet);
            totalSize++;
            notEmpty.signal();
            return true;

        } finally {
            lock.unlock();
        }
    }

    /*
     * consumer if packet is available
     * wait for producer's signal if all queues are empty
     * Non-weighted scheduling - removeHighestPriority()
     */
    public Packet blockingDequeue() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (totalSize == 0) {
                notEmpty.await();
            }
            Packet packet =  popPacket();
            return packet;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Packet nonBlockingDequeue() {
        lock.lock();
        try {
            if (totalSize == 0) return null;
            return popPacket();
        } finally {
            lock.unlock();
        }
    }

    /*
    * pick queue using strategy
    * pop from the queue
    * remove the queue from map if queue.isEmpty()
    */
    private Packet popPacket() {

        Integer priority = dequeueStrategy.pop(queues);

        if (priority == null) {
            return null;
        }

        Deque<Packet> queue = queues.get(priority);

        if (queue == null || queue.isEmpty()) {
            return null;
        }

        Packet packet = queue.pollFirst();

        if (queue.isEmpty()) {
            queues.remove(priority);
        }

        totalSize--;
        return packet;
    }
}
