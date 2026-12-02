class Solution {
    public int maximumSaleItems(int[][] items, int budget) {
        int n = items.length;
        int minPrice = Integer.MAX_VALUE;
        
        // Step 1: Precompute frequency of each factor (1 <= factor <= 1500)
        int[] freq = new int[1501];
        for (int[] item : items) {
            freq[item[0]]++;
            minPrice = Math.min(minPrice, item[1]);
        }
        
        // Precompute how many items have a factor divisible by f
        int[] multiplesCount = new int[1501];
        for (int f = 1; f <= 1500; f++) {
            for (int multiple = f; multiple <= 1500; multiple += f) {
                multiplesCount[f] += freq[multiple];
            }
        }
        
        // Step 2: 0/1 Knapsack for buying at most 1 copy of each item type
        // dp[w] = max items (purchased + free) obtained by spending exactly w on unique items
        int[] dp = new int[budget + 1];
        java.util.Arrays.fill(dp, -1);
        dp[0] = 0;
        
        for (int[] item : items) {
            int factor = item[0];
            int price = item[1];
            
            // Value = 1 (the item itself) + (multiplesCount[factor] - 1) (other items divisible by factor)
            int value = multiplesCount[factor];
            
            for (int w = budget; w >= price; w--) {
                if (dp[w - price] != -1) {
                    dp[w] = Math.max(dp[w], dp[w - price] + value);
                }
            }
        }
        
        // Step 3: Spend any remaining budget on the cheapest item available
        int maxTotal = 0;
        for (int w = 0; w <= budget; w++) {
            if (dp[w] != -1) {
                int extraCopies = (budget - w) / minPrice;
                maxTotal = Math.max(maxTotal, dp[w] + extraCopies);
            }
        }
        
        return maxTotal;
    }
}