import java.util.*;

class VideoData {
    String videoId;
    String content; // Simulated content

    public VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

class MultiLevelCache {

    // L1 Cache: in-memory, access-ordered LinkedHashMap
    private final LinkedHashMap<String, VideoData> l1Cache;
    private final int L1_CAPACITY = 10000;

    // L2 Cache: simulate SSD with hashmap and access counts
    private final HashMap<String, VideoData> l2Cache = new HashMap<>();
    private final HashMap<String, Integer> l2AccessCount = new HashMap<>();
    private final int L2_CAPACITY = 100000;
    private final int PROMOTION_THRESHOLD = 5;

    // L3: Simulated database
    private final HashMap<String, VideoData> database = new HashMap<>();

    // Stats
    private int l1Hits = 0, l1Misses = 0;
    private int l2Hits = 0, l2Misses = 0;
    private int l3Hits = 0, l3Misses = 0;

    public MultiLevelCache() {
        // L1 LinkedHashMap with access-order for LRU
        l1Cache = new LinkedHashMap<>(L1_CAPACITY, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                return size() > L1_CAPACITY;
            }
        };
    }

    // Simulate adding video to database
    public void addToDatabase(VideoData video) {
        database.put(video.videoId, video);
    }

    public VideoData getVideo(String videoId) {
        long start = System.nanoTime();

        // Check L1
        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            return l1Cache.get(videoId);
        } else {
            l1Misses++;
        }

        // Check L2
        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            int count = l2AccessCount.getOrDefault(videoId, 0) + 1;
            l2AccessCount.put(videoId, count);

            // Promote to L1 if threshold exceeded
            if (count >= PROMOTION_THRESHOLD) {
                promoteToL1(videoId);
            }
            return l2Cache.get(videoId);
        } else {
            l2Misses++;
        }

        // Check L3 (database)
        if (database.containsKey(videoId)) {
            l3Hits++;
            VideoData video = database.get(videoId);

            // Add to L2
            addToL2(video);
            return video;
        } else {
            l3Misses++;
            return null; // not found
        }
    }

    private void promoteToL1(String videoId) {
        VideoData video = l2Cache.get(videoId);
        if (video != null) {
            l1Cache.put(videoId, video);
            // Reset access count after promotion
            l2AccessCount.put(videoId, 0);
        }
    }

    private void addToL2(VideoData video) {
        if (l2Cache.size() >= L2_CAPACITY) {
            // Simple eviction: remove a random entry (or implement LRU if desired)
            String keyToRemove = l2Cache.keySet().iterator().next();
            l2Cache.remove(keyToRemove);
            l2AccessCount.remove(keyToRemove);
        }
        l2Cache.put(video.videoId, video);
        l2AccessCount.put(video.videoId, 1);
    }

    // Cache statistics
    public void printStatistics() {
        int totalRequests = l1Hits + l1Misses;
        System.out.println("L1 Hits: " + l1Hits + ", Misses: " + l1Misses);
        System.out.println("L2 Hits: " + l2Hits + ", Misses: " + l2Misses);
        System.out.println("L3 Hits: " + l3Hits + ", Misses: " + l3Misses);

        double l1HitRate = totalRequests > 0 ? l1Hits * 100.0 / totalRequests : 0;
        double l2HitRate = (l1Misses + l2Hits + l2Misses) > 0 ? l2Hits * 100.0 / (l1Misses + l2Hits + l2Misses) : 0;
        double l3HitRate = (l3Hits + l3Misses) > 0 ? l3Hits * 100.0 / (l3Hits + l3Misses) : 0;

        System.out.printf("Hit Rates → L1: %.1f%%, L2: %.1f%%, L3: %.1f%%%n", l1HitRate, l2HitRate, l3HitRate);
    }

    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache();

        // Simulate adding videos to database
        for (int i = 1; i <= 200; i++) {
            cache.addToDatabase(new VideoData("video_" + i, "Content of video " + i));
        }

        // Simulate requests
        cache.getVideo("video_123"); // miss L1, miss L2, hit L3
        cache.getVideo("video_123"); // L2 hit, access count = 2
        cache.getVideo("video_123"); // L2 hit, access count = 3
        cache.getVideo("video_123"); // L2 hit, access count = 4
        cache.getVideo("video_123"); // L2 hit, access count = 5 → promote to L1

        cache.getVideo("video_123"); // L1 hit

        cache.printStatistics();
    }
}
