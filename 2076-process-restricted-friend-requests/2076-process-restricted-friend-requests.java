class Solution {
    private static class DSU {
        int[] parent;
        int[] rank;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return;

            if (rank[rx] < rank[ry]) {
                parent[rx] = ry;
            } else if (rank[rx] > rank[ry]) {
                parent[ry] = rx;
            } else {
                parent[ry] = rx;
                rank[rx]++;
            }
        }
    }

    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        DSU dsu = new DSU(n);
        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int rootU = dsu.find(requests[i][0]);
            int rootV = dsu.find(requests[i][1]);

            // Already in the same friend group -> always valid
            if (rootU == rootV) {
                ans[i] = true;
                continue;
            }

            boolean allowed = true;
            for (int[] res : restrictions) {
                int rootX = dsu.find(res[0]);
                int rootY = dsu.find(res[1]);

                // Merging rootU and rootV would connect rootX and rootY
                if ((rootU == rootX && rootV == rootY) || (rootU == rootY && rootV == rootX)) {
                    allowed = false;
                    break;
                }
            }

            ans[i] = allowed;
            if (allowed) {
                dsu.union(rootU, rootV);
            }
        }

        return ans;
    }
}