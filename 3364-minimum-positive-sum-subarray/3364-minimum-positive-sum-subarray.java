import java.util.List;
                                                                            
class Solution {
    public int minimumSumSubarray(List<Integer> nums, int l, int r) {
        int n = nums.size();
        int minSum = Integer.MAX_VALUE;
        boolean found = false;

        for (int start = 0; start < n; start++) {
            int currentSum = 0;
            for (int end = start; end < n; end++) {
                currentSum += nums.get(end);
                int length = end - start + 1;

                if (length >= l && length <= r && currentSum > 0) {
                    minSum = Math.min(minSum, currentSum);
                    found = true;
                }

                // A subarray starting at `start` cannot grow to a valid length > r
                if (length >= r) {
                    break;
                }
            }
        }

        return found ? minSum : -1;
    }
}