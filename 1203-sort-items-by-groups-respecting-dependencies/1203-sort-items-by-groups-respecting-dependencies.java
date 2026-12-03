import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // Step 1: Assign unique virtual group IDs to ungrouped (-1) items
        int[] effGroup = Arrays.copyOf(group, n);
        int nextGroupId = m;
        for (int i = 0; i < n; i++) {
            if (effGroup[i] == -1) {
                effGroup[i] = nextGroupId++;
            }
        }
        int totalGroups = nextGroupId;

        // Step 2: Build item graph and group graph
        List<List<Integer>> itemAdj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            itemAdj.add(new ArrayList<>());
        }
        int[] itemIndegree = new int[n];

        List<List<Integer>> groupAdj = new ArrayList<>(totalGroups);
        for (int g = 0; g < totalGroups; g++) {
            groupAdj.add(new ArrayList<>());
        }
        int[] groupIndegree = new int[totalGroups];
        Set<Long> seenGroupEdges = new HashSet<>();

        for (int v = 0; v < n; v++) {
            int gv = effGroup[v];
            for (int u : beforeItems.get(v)) {
                // Item dependency: u -> v
                itemAdj.get(u).add(v);
                itemIndegree[v]++;

                // Group dependency: gu -> gv when in different groups
                int gu = effGroup[u];
                if (gu != gv) {
                    long edgeKey = (((long) gu) << 32) | (gv & 0xffffffffL);
                    if (seenGroupEdges.add(edgeKey)) {
                        groupAdj.get(gu).add(gv);
                        groupIndegree[gv]++;
                    }
                }
            }
        }

        // Step 3: Topological sort on items and groups
        List<Integer> itemOrder = topoSort(itemAdj, itemIndegree, n);
        if (itemOrder.isEmpty()) {
            return new int[0];
        }

        List<Integer> groupOrder = topoSort(groupAdj, groupIndegree, totalGroups);
        if (groupOrder.isEmpty()) {
            return new int[0];
        }

        // Step 4: Bucket sorted items by effective group and emit in group order
        Map<Integer, List<Integer>> itemsByGroup = new HashMap<>();
        for (int item : itemOrder) {
            itemsByGroup.computeIfAbsent(effGroup[item], k -> new ArrayList<>()).add(item);
        }

        int[] ans = new int[n];
        int idx = 0;
        for (int g : groupOrder) {
            List<Integer> bucket = itemsByGroup.get(g);
            if (bucket != null) {
                for (int item : bucket) {
                    ans[idx++] = item;
                }
            }
        }

        return ans;
    }

    private List<Integer> topoSort(List<List<Integer>> adj, int[] indegree, int count) {
        Deque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < count; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>(count);
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);
            for (int nxt : adj.get(curr)) {
                if (--indegree[nxt] == 0) {
                    queue.offer(nxt);
                }
            }
        }

        return order.size() == count ? order : Collections.emptyList();
    }
}