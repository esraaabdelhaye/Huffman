import java.util.Arrays;
import java.util.Comparator;

public class WeightedActivitySelection {
    private static final int START = 0, FINISH = 1, WEIGHT = 2;

    public static long maxWeight(long[][] rows) {
        int n = rows.length;
        if (n == 0) return 0;

        Arrays.sort(rows, Comparator.comparingLong(r -> r[FINISH]));  // sort by finish time

        long[] dp = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            long[] cur = rows[i - 1];
            int p = countEndingBy(rows, i - 1, cur[START]);
            dp[i] = Math.max(dp[i - 1], dp[p] + cur[WEIGHT]);
        }
        return dp[n];
    }

    private static int countEndingBy(long[][] a, int hi, long start) {
        int lo = 0, h = hi;
        while (lo < h) {
            int mid = (lo + h) >>> 1;
            if (a[mid][FINISH] <= start) lo = mid + 1;
            else h = mid;
        }
        return lo;
    }
}

