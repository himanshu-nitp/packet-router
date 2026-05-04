Packet Router

Overview
--------
This project implements an in-memory packet routing system that prioritizes packets based on type, size, and arrival time. 
The focus is on performance, concurrency, and extensibility.

Packet Rules
------------
Each packet has:
- Type:
  - Management (higher priority)
  - User

- Size:
  - Large (higher priority)
  - Small

Priority order:
1. Management + Large
2. Management + Small
3. User + Large
4. User + Small

If multiple packets have the same priority, they are processed in FIFO order (older packets first).

Design Approach
---------------
Instead of a single PriorityQueue, this implementation uses bucketed queues:
- Our in-memory structure - TreeMap<Priority, BucketQueue> (other way might have been ArrayList<BucketQueue> - here arrayList index will act as priority)
- Each bucket is a FIFO queue (Deque)
- Dequeue scans buckets in priority order

This avoids re-sorting overhead for each packet and provides near O(log(n)) (n = priorities, very small in number)
performance for enqueue and dequeue operations.

Key Components
--------------
1. Packet
   - Represents packet type, size, and arrival time
   - Arrival time enables calculation for aging to strategise dequeue

2. Router
   - Handles enqueue and dequeue operations
   - Maintains thread safety using locks and condition variables

3. Dequeue Strategy (Extensible)
   - Allows plugging in different scheduling policies
   - Examples:
     - Basic strict priority
     - Aging-based scheduling

4. Capacity Policy
   - To control per-priority capacity
   - Can be extended for backpressure handling

Concurrency
-----------
- Uses ReentrantLock for thread safety
- Condition variables allow blocking dequeue when queues are empty
- Designed to be safe for multiple producers and consumers

Performance
-----------
- Enqueue: O(1)
- Dequeue: O(log(n)) (n = number of priority buckets)
- Avoids heap operations of a traditional PriorityQueue

Extensibility
-------------
The design allows:
- Adding new scheduling strategies
- Changing priority rules centrally
- Supporting fairness mechanisms (e.g., aging, quotas)

Future Improvements
-------------------
- Implement starvation prevention (aging or weighted scheduling)
- Add blocking enqueue with backpressure
- Introduce metrics and monitoring hooks
- Make priority rules configurable at runtime

Summary
-------
This project demonstrates a scalable and extensible approach to packet prioritization using efficient data structures
and concurrency-safe design, suitable for high-throughput systems like routers.
