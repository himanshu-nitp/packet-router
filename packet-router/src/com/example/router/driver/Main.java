package com.example.router.driver;

import com.example.router.core.PriorityPacketRouter;
import com.example.router.dequeuestrategy.RemoveHighestPriority;
import com.example.router.model.ManagementPacket;
import com.example.router.model.UserPacket;
import com.example.router.model.Packet;
import com.example.router.model.PacketSize;
import com.example.router.policy.DefaultCapacityPolicy;
import com.example.router.policy.TestingCapacityPolicy;

import java.util.Random;

public class Main {

    static void basicEnqueueAndDequeue() {
        PriorityPacketRouter router =
                new PriorityPacketRouter(
                        new DefaultCapacityPolicy(),
                        20,
                        new RemoveHighestPriority()
                );

        try {
            router.nonBlockingEnqueue(new UserPacket(PacketSize.SMALL, "USER + SMALL"));
            router.nonBlockingEnqueue(new ManagementPacket(PacketSize.SMALL, "MANAGEMENT + SMALL"));
            router.nonBlockingEnqueue(new UserPacket(PacketSize.LARGE, "USER + LARGE"));
            router.nonBlockingEnqueue(new ManagementPacket(PacketSize.LARGE, "MANAGEMENT + LARGE"));
            System.out.println("Consumed: " + router.blockingDequeue());
            System.out.println("Consumed: " + router.blockingDequeue());
            System.out.println("Consumed: " + router.blockingDequeue());
            System.out.println("Consumed: " + router.blockingDequeue());
        } catch (InterruptedException ie) {
            System.out.println(ie.getMessage());
        }
    }

    static void producerConsumerMultithreadingSimulation() {
        PriorityPacketRouter router =
                new PriorityPacketRouter(
                        new TestingCapacityPolicy(),
                        12,
                        new RemoveHighestPriority()
                );

        //Producer
        Runnable producer = () -> {
            Random random = new Random();
            try {
                for(int count = 0; count < 20; count++) {
                    Packet p;
                    int flag = random.nextInt(4);
                    if (flag == 0) {
                        p = new ManagementPacket(PacketSize.LARGE, "MGMT-" + count);
                    } else if (flag == 1) {
                        p = new ManagementPacket(PacketSize.SMALL, "MGMT-" + count);
                    }  else if (flag == 2) {
                        p = new UserPacket(PacketSize.LARGE, "USER-" + count);
                    } else {
                        p = new UserPacket(PacketSize.SMALL, "USER-" + count);
                    }

                    boolean success = router.nonBlockingEnqueue(p);
                    if (success) {
                        System.out.println("Enqueued: " + p);
                    } else {
                        System.out.println("Dropped: " + p);
                    }
                    Thread.sleep(250);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        //Consumer
        Runnable consumer = () -> {
            try {
                while (true) {
                    Packet p = router.blockingDequeue();
                    System.out.println("Consumed: " + p);
                    //slower consumer
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        //Start threads
        Thread producerThread1 = new Thread(producer, "Producer-1");
        Thread consumerThread1 = new Thread(consumer, "Consumer-1");
        Thread consumerThread2 = new Thread(consumer, "Consumer-2");

        producerThread1.start();

        //T1- main thread sleep - let queue gets full and consumer will start after that
        //shows overflow packets getting dropped
        try {
            Thread.sleep(7000); // should be more than producer sleeping time for overflow
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        consumerThread1.start();
        consumerThread2.start();

        //T2- main thread sleep - let consumers consume all the packets
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("======now producer will produce and consumer will start consuming after signal=====");
        System.out.println("======produce - consume - overflow dropped=====");
        //T3- now producer will produce and consumer will start consuming after signal
        //produce - consume - overflow dropped
        new Thread(producer, "Producer-2").start();


        //let consume everything and then interrupt consumers
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        consumerThread1.interrupt();
        consumerThread2.interrupt();
    }

    public static void main(String[] args) {
        System.out.println("==============basicEnqueueAndDequeue==============");
        Main.basicEnqueueAndDequeue();
        System.out.println("======producerConsumerMultithreadingSimulation====");
        Main.producerConsumerMultithreadingSimulation();

    }
}
