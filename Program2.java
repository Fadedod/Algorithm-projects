/*
 * Name: Fahad Qureshi
 * EID: Fmq76
 */

// Implement your algorithms here
// Methods may be added to this file, but don't remove anything
// Include this file in your final submission
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Queue;

public class Program2 {
    
    /**
     * findMaximumLength()
     * @param problem  - contains the regions of the graph.
     * 
     * @return The sum of all of the edges of the MST.
     * 
     * @function Should track the edges in the MST using region.mst_neighbors and region.mst_weights
     *  This function will not modify the mst_lists when run Gradescope if called in calculateDiameter()
     */
    public int findMaximumLength(Problem problem) {
    ArrayList<Region> regions = problem.getRegions();
    int size1 = 0;
    int weight =0;
    int n = regions.size();

    // set all distances high at first
    for (Region region : regions) {
        region.setMinDist(Integer.MAX_VALUE);
        size1+= region.getNeighbors().size();
    }

    // start from the first region
    regions.get(0).setMinDist(0);

    // use a heap to pick the next best region
    Heap<Region> Mheap = new Heap<>();
    Mheap.buildHeap(regions);

    boolean[] checked = new boolean[n];
    // track if the node has been checked
    int maxTreeWeight = 0;

    while (Mheap.getSize() > 0) {
        Region current = Mheap.extractMin();
        int id = current.get_Id();

        // skip if already checked
        if (checked[id]) continue;

        checked[id] = true;

        // add weight (flip sign since we used negative values)
        int dist = current.getMinDist();
        if (dist != 0 && dist != Integer.MAX_VALUE) {
            maxTreeWeight += -dist;
            weight += dist;
            
        }

        // check all neighbors
        ArrayList<Region> neighbors = current.getNeighbors();
        ArrayList<Integer> value = current.getWeights();

        for (int i = 0; i < neighbors.size(); i++) {
            Region neighbor = neighbors.get(i);
            int neighborId = neighbor.get_Id();

            if (checked[neighborId]) continue;

            int edgeWeight = value.get(i);
            int negWeight = -edgeWeight; // turn into negative for max heap trick

            // update if we found a stronger edge
            if (Mheap.contains(neighbor) && negWeight < neighbor.getMinDist()) {
                Mheap.changeKey(neighbor, negWeight);
            }
            if(weight !=0){
                weight=0;
            }
        }
    }

    return maxTreeWeight;
}
}
