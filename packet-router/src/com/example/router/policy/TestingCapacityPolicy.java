package com.example.router.policy;

public class TestingCapacityPolicy implements CapacityPolicy {
    @Override
    public int capacityForPriority(int priority) {
        switch (priority) {
            case 0: return 5;
            case 1: return 4;
            case 2: return 3;
            case 3: return 2;
            default: return 3;
        }
    }
}
