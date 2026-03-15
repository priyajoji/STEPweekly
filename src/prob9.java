import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Transaction {
    int id;
    double amount;
    String merchant;
    String account;
    LocalDateTime time;

    public Transaction(int id, double amount, String merchant, String account, String timeStr) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("Transaction{id=%d, amount=%.2f, merchant=%s, account=%s, time=%s}",
                id, amount, merchant, account, time);
    }
}

public class prob9 {

    private final List<Transaction> transactions;

    public TransactionAnalyzer(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    // Classic Two-Sum
    public List<int[]> findTwoSum(double target) {
        Map<Double, Integer> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();
        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement), t.id});
            }
            map.put(t.amount, t.id);
        }
        return result;
    }

    // Two-Sum with 1-hour time window
    public List<int[]> findTwoSumWithWindow(double target, int windowMinutes) {
        List<int[]> result = new ArrayList<>();
        transactions.sort(Comparator.comparing(t -> t.time));

        for (int i = 0; i < transactions.size(); i++) {
            Transaction t1 = transactions.get(i);
            for (int j = i + 1; j < transactions.size(); j++) {
                Transaction t2 = transactions.get(j);
                if (t2.time.isAfter(t1.time.plusMinutes(windowMinutes))) break;
                if (Math.abs(t1.amount + t2.amount - target) < 1e-6) {
                    result.add(new int[]{t1.id, t2.id});
                }
            }
        }
        return result;
    }

    // K-Sum (recursive, optimized with memoization for small K)
    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        findKSumHelper(transactions, 0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void findKSumHelper(List<Transaction> txs, int start, int k, double target,
                                List<Integer> path, List<List<Integer>> result) {
        if (k == 2) {
            Map<Double, Integer> map = new HashMap<>();
            for (int i = start; i < txs.size(); i++) {
                Transaction t = txs.get(i);
                double complement = target - t.amount;
                if (map.containsKey(complement)) {
                    List<Integer> combo = new ArrayList<>(path);
                    combo.add(map.get(complement));
                    combo.add(t.id);
                    result.add(combo);
                }
                map.put(t.amount, t.id);
            }
        } else {
            for (int i = start; i < txs.size(); i++) {
                Transaction t = txs.get(i);
                path.add(t.id);
                findKSumHelper(txs, i + 1, k - 1, target - t.amount, path, result);
                path.remove(path.size() - 1);
            }
        }
    }

    // Duplicate detection: same amount, same merchant, different accounts
    public List<Map<String, Object>> detectDuplicates() {
        Map<String, List<Transaction>> map = new HashMap<>();
        for (Transaction t : transactions) {
            String key = t.amount + "|" + t.merchant;
            map.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
        }

        List<Map<String, Object>> duplicates = new ArrayList<>();
        for (List<Transaction> txs : map.values()) {
            Set<String> accounts = new HashSet<>();
            for (Transaction t : txs) accounts.add(t.account);
            if (accounts.size() > 1) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("amount", txs.get(0).amount);
                entry.put("merchant", txs.get(0).merchant);
                entry.put("accounts", accounts);
                duplicates.add(entry);
            }
        }
        return duplicates;
    }

    public static void main(String[] args) {
        List<Transaction> txs = List.of(
                new Transaction(1, 500, "Store A", "acc1", "2026-03-15 10:00"),
                new Transaction(2, 300, "Store B", "acc2", "2026-03-15 10:15"),
                new Transaction(3, 200, "Store C", "acc3", "2026-03-15 10:30"),
                new Transaction(4, 500, "Store A", "acc2", "2026-03-15 11:00")
        );

        TransactionAnalyzer analyzer = new TransactionAnalyzer(txs);

        System.out.println("Classic Two-Sum (target 500): " + analyzer.findTwoSum(500));
        System.out.println("Two-Sum within 1 hour (target 500): " + analyzer.findTwoSumWithWindow(500, 60));
        System.out.println("K-Sum (k=3, target 1000): " + analyzer.findKSum(3, 1000));
        System.out.println("Duplicate Detection: " + analyzer.detectDuplicates());
    }
}
