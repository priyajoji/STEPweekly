import java.util.*;
import java.nio.file.*;
import java.io.IOException;

public class prob4{

    private final int N_GRAM_SIZE;
    private final Map<String, Set<String>> nGramIndex; // n-gram -> set of document IDs

    public PlagiarismDetector(int nGramSize) {
        this.N_GRAM_SIZE = nGramSize;
        this.nGramIndex = new HashMap<>();
    }

    // Break a document into n-grams
    private List<String> extractNGrams(String text) {
        String[] words = text.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+");
        List<String> nGrams = new ArrayList<>();
        for (int i = 0; i <= words.length - N_GRAM_SIZE; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N_GRAM_SIZE; j++) {
                sb.append(words[i + j]).append(" ");
            }
            nGrams.add(sb.toString().trim());
        }
        return nGrams;
    }

    // Index a document (store its n-grams)
    public void indexDocument(String documentId, String text) {
        List<String> nGrams = extractNGrams(text);
        for (String nGram : nGrams) {
            nGramIndex.computeIfAbsent(nGram, k -> new HashSet<>()).add(documentId);
        }
        System.out.println("Indexed " + documentId + " → " + nGrams.size() + " n-grams");
    }

    // Analyze a new document against indexed documents
    public void analyzeDocument(String documentId, String text) {
        List<String> nGrams = extractNGrams(text);
        Map<String, Integer> matchCounts = new HashMap<>();

        // Count matches with other documents
        for (String nGram : nGrams) {
            Set<String> docs = nGramIndex.get(nGram);
            if (docs != null) {
                for (String doc : docs) {
                    if (!doc.equals(documentId)) { // skip self
                        matchCounts.put(doc, matchCounts.getOrDefault(doc, 0) + 1);
                    }
                }
            }
        }

        // Report top matches
        System.out.println("Analyzed " + documentId + " → Extracted " + nGrams.size() + " n-grams");
        matchCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .forEach(entry -> {
                    int matched = entry.getValue();
                    double similarity = (matched * 100.0) / nGrams.size();
                    String status = similarity > 50 ? "PLAGIARISM DETECTED" : "suspicious";
                    System.out.printf("→ Found %d matching n-grams with \"%s\" → Similarity: %.1f%% (%s)%n",
                            matched, entry.getKey(), similarity, status);
                });
    }

    // Example usage
    public static void main(String[] args) throws IOException {
        PlagiarismDetector detector = new PlagiarismDetector(5); // 5-grams

        // Simulate loading previous essays
        detector.indexDocument("essay_089.txt", "This is a sample document used for plagiarism testing...");
        detector.indexDocument("essay_092.txt", "Another essay text that contains some overlapping content...");

        // Analyze a new submission
        detector.analyzeDocument("essay_123.txt", "This is a sample document used for plagiarism testing...");
    }
}
