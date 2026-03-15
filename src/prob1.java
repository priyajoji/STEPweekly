import java.util.*;

public class prob1{

    // Stores existing usernames -> userId (or any value, we only care about keys)
    private HashMap<String, Integer> usernameMap;

    // Stores frequency of attempted usernames
    private HashMap<String, Integer> attemptFrequency;

    // For thread safety in concurrent checks
    private final Object lock = new Object();

    public UsernameChecker() {
        usernameMap = new HashMap<>();
        attemptFrequency = new HashMap<>();
    }

    // Add an existing username (simulates registered user)
    public void registerUsername(String username, int userId) {
        usernameMap.put(username.toLowerCase(), userId);
    }

    // Check availability
    public boolean checkAvailability(String username) {
        username = username.toLowerCase();

        synchronized(lock) {
            // Track attempt frequency
            attemptFrequency.put(username, attemptFrequency.getOrDefault(username, 0) + 1);
        }

        // O(1) lookup
        return !usernameMap.containsKey(username);
    }

    // Suggest alternative usernames if taken
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        String base = username.toLowerCase();

        // Try appending numbers
        for (int i = 1; i <= 5; i++) {
            String alt = base + i;
            if (!usernameMap.containsKey(alt)) suggestions.add(alt);
        }

        // Try inserting dots
        if (base.contains("_")) {
            String alt = base.replace("_", ".");
            if (!usernameMap.containsKey(alt)) suggestions.add(alt);
        }

        // Can add more rules (prefix/suffix, random chars, etc.)
        return suggestions;
    }

    // Get the most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }
        return mostAttempted;
    }

    public static void main(String[] args) {
        UsernameChecker checker = new UsernameChecker();

        // Simulate existing usernames
        checker.registerUsername("john_doe", 1);
        checker.registerUsername("admin", 2);

        System.out.println(checker.checkAvailability("john_doe")); // false
        System.out.println(checker.checkAvailability("jane_smith")); // true

        System.out.println(checker.suggestAlternatives("john_doe")); // [john_doe1, john_doe2, john.doe]

        // Simulate multiple attempts
        for (int i = 0; i < 10543; i++) checker.checkAvailability("admin");
        System.out.println(checker.getMostAttempted()); // admin
    }
}
