package com.performance.json.metrics;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Thread-safe GC metrics collection.
 * Tracks garbage collection counts and times across all GC beans.
 */
public class GcMetrics {
    private final List<GarbageCollectorMXBean> gcBeans;
    private final Map<String, Long> initialCounts;
    private final Map<String, Long> initialTimes;

    /**
     * Creates a new GcMetrics instance and captures initial GC state.
     */
    public GcMetrics() {
        this.gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        this.initialCounts = new HashMap<>();
        this.initialTimes = new HashMap<>();
        captureInitialState();
    }

    /**
     * Captures the initial state of all GC beans.
     */
    private void captureInitialState() {
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName();
            initialCounts.put(name, gcBean.getCollectionCount());
            initialTimes.put(name, gcBean.getCollectionTime());
        }
    }

    /**
     * Returns the total number of GC cycles since this instance was created.
     *
     * @return total GC count delta
     */
    public long getTotalGcCount() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName();
            Long initialCount = initialCounts.get(name);
            if (initialCount != null) {
                long currentCount = gcBean.getCollectionCount();
                if (currentCount >= 0 && initialCount >= 0) {
                    total += (currentCount - initialCount);
                }
            }
        }
        return total;
    }

    /**
     * Returns the total time spent in GC (milliseconds) since this instance was created.
     *
     * @return total GC time in milliseconds
     */
    public long getTotalGcTimeMillis() {
        long total = 0;
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName();
            Long initialTime = initialTimes.get(name);
            if (initialTime != null) {
                long currentTime = gcBean.getCollectionTime();
                if (currentTime >= 0 && initialTime >= 0) {
                    total += (currentTime - initialTime);
                }
            }
        }
        return total;
    }

    /**
     * Returns detailed GC statistics per collector.
     *
     * @return map of GC collector name to statistics
     */
    public Map<String, GcStats> getDetailedStats() {
        Map<String, GcStats> stats = new HashMap<>();
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName();
            Long initialCount = initialCounts.get(name);
            Long initialTime = initialTimes.get(name);

            if (initialCount != null && initialTime != null) {
                long currentCount = gcBean.getCollectionCount();
                long currentTime = gcBean.getCollectionTime();

                long countDelta = Math.max(0, currentCount - initialCount);
                long timeDelta = Math.max(0, currentTime - initialTime);

                stats.put(name, new GcStats(name, countDelta, timeDelta));
            }
        }
        return stats;
    }

    /**
     * Returns the names of all GC collectors.
     *
     * @return list of GC collector names
     */
    public List<String> getCollectorNames() {
        return gcBeans.stream()
                .map(GarbageCollectorMXBean::getName)
                .toList();
    }

    /**
     * Immutable GC statistics for a single collector.
     */
    public static class GcStats {
        private final String collectorName;
        private final long collectionCount;
        private final long collectionTimeMillis;

        public GcStats(String collectorName, long collectionCount, long collectionTimeMillis) {
            this.collectorName = collectorName;
            this.collectionCount = collectionCount;
            this.collectionTimeMillis = collectionTimeMillis;
        }

        public String getCollectorName() {
            return collectorName;
        }

        public long getCollectionCount() {
            return collectionCount;
        }

        public long getCollectionTimeMillis() {
            return collectionTimeMillis;
        }

        @Override
        public String toString() {
            return String.format("GcStats{name='%s', count=%d, time=%dms}",
                    collectorName, collectionCount, collectionTimeMillis);
        }
    }
}