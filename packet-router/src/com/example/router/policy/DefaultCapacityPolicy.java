package com.example.router.policy;

public class DefaultCapacityPolicy implements CapacityPolicy {
    @Override
    public int capacityForPriority(int priority) {
        switch (priority) {
            case 0: return 100;
            case 1: return 80;
            case 2: return 50;
            case 3: return 30;
            default: return 60;
        }
    }
}
