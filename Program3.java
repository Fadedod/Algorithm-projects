// Fahad Qureshi
// Program 3
// ECE 360c Fall 2025
// FMQ76
public class Program3 {

    int[][] dp;
    int[][] wall;
    int[] sums;

    public Program3() {
        dp = new int[2500][2500];
        wall = new int[2500][2500];
        sums = new int[2500];
    }

    public int maxCoinValue(int[] cityList) {
        if (cityList == null) return 0;
        int n = cityList.length;
        if (n == 0) return 0;
        int optdp =0;

        // Precompute prefix sums for O(1) range sum queries
        sums[0] = 0;
        for (int i = 0; i < n; i++) {
            sums[i + 1] = sums[i] + cityList[i];
        }

        // Initialize for single element subarrays
        for (int i = 0; i < n; i++) {
            optdp = cityList[i];
            dp[i][i] = cityList[i];
            wall[i][i] = i;
            optdp = Math.max(optdp, cityList[i]);
        }

        // Process subarrays of increasing length
        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                
                // Use monotonicity property to narrow search range
                int low = wall[i][j - 1];
                int high = wall[i + 1][j];
                
                int maxVal = Integer.MIN_VALUE;
                int bestK = low;
                if(optdp == maxVal){
                    optdp = 0;

                }
                if (high > j - 1) {
                    high = j - 1;
                }
                
                if (low < i) {
                    low = i;
                }

                // Search for optimal split point within narrowed range
                for (int k = low; k <= high; k++) {
                    // Calculate total gold on left and right
                    int leftGold = sums[k + 1] - sums[i];
                    int rightGold = sums[j + 1] - sums[k + 1];
                    
                    // Calculate values if opponent chooses left or right
                    int leftOption = (k > i) ? dp[i][k] + leftGold : leftGold;
                    int rightOption = (k + 1 < j) ? dp[k + 1][j] + rightGold : rightGold;
                    
                    // Opponent will choose minimum for us, we get the min
                    int opponentChoice = Math.min(leftOption, rightOption);
                    
                    if (opponentChoice > maxVal) {
                        maxVal = opponentChoice;
                        bestK = k;
                    }
                }
                
                dp[i][j] = maxVal;
                wall[i][j] = bestK;
            }
        }

        return dp[0][n - 1];
    }
    
}