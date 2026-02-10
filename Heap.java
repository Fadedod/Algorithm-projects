// Fmq76
// Fahad Qureshi

import java.util.ArrayList;

public class Heap<HeapMemberGeneric extends HeapMember> {
    private ArrayList<HeapMemberGeneric> minHeap;

    public Heap() {
        minHeap = new ArrayList<>();
    }

    private void heapifyUp(int i) {
        int parent;
         if (i == 0) {
            
            parent = 0;
        }else parent = (i-1)/2;

        if (minHeap.get(parent).getValue() > minHeap.get(i).getValue() && i > 0)
        {
            HeapMemberGeneric swapedHeapMember = minHeap.get(i);
            swapedHeapMember.setIndex(parent);
            minHeap.get(parent).setIndex(i);
            minHeap.set(i,minHeap.get(parent));
            minHeap.set(parent,swapedHeapMember);

            heapifyUp(parent);

        }
    }

    private void heapifyDown(int i) {
        int value = minHeap.get(i).getValue();
        int size = minHeap.size();
        int leftIdx = 2 * i + 1;
        int rightIdx = 2 * i + 2;
        
        if (leftIdx >= size) return;
        
        int smallerChild = leftIdx;
        
        if (rightIdx < size) {
            if (minHeap.get(rightIdx).getValue() < minHeap.get(leftIdx).getValue()) {
                smallerChild = rightIdx;
                value = minHeap.get(rightIdx).getValue();
            }
        }
        
        if (minHeap.get(smallerChild).getValue() < minHeap.get(i).getValue()) {
            HeapMemberGeneric current = minHeap.get(i);
            HeapMemberGeneric child = minHeap.get(smallerChild);
            
            current.setIndex(smallerChild);
            child.setIndex(i);
            
            minHeap.set(i, child);
            minHeap.set(smallerChild, current);
            
            heapifyDown(smallerChild);
        }
    }

    /**
     * buildHeap(ArrayList<HeapMember> heap_members)
     * Given an ArrayList of Regions, build a min-heap keyed on each HeapMember's minDist
     * Time Complexity - O(nlog(n)) or O(n)
     *
     * @param heap_members
     */
    public void buildHeap(ArrayList<HeapMemberGeneric> heap_members) {
         for(int i = 0; i < heap_members.size(); i++){
            heap_members.get(i).setIndex(i);
            minHeap.add(heap_members.get(i));
        }
        int firstIndex = (heap_members.size()/2)-1;

        for(int k = firstIndex; k > -1; k--){
            heapifyDown(k);
        }

    }

    /**
     * insertNode(HeapMemberGeneric in)
     * Insert a HeapMemberGeneric into the heap.
     * Time Complexity - O(log(n))
     *
     * @param in - the HeapMemberGeneric to insert.
     */
    public void insertNode(HeapMemberGeneric in) {
        int newIdx = minHeap.size();
        in.setIndex(newIdx);
        minHeap.add(in);
        heapifyUp(newIdx);
    }

    /**
     * findMin()
     * Time Complexity - O(1)
     *
     * @return the minimum element of the heap.
     */
    public HeapMemberGeneric findMin() {
        return minHeap.isEmpty() ? null : minHeap.get(0);
    }

    /**
     * extractMin()
     * Time Complexity - O(log(n))
     *
     * @return the minimum element of the heap, AND removes the element from said heap.
     */
    public HeapMemberGeneric extractMin() {
        if (minHeap.isEmpty()) return null;
        
        int lastIdx = minHeap.size() - 1;
        HeapMemberGeneric root = minHeap.get(0);
        HeapMemberGeneric lastNode = minHeap.get(lastIdx);
        
        minHeap.set(0, lastNode);
        lastNode.setIndex(0);
        
        minHeap.remove(lastIdx);
        root.setIndex(-1);
        
        if (minHeap.size() > 0) {
            heapifyDown(0);
        }
        
        return root;
    }

    /**
     * delete(HeapMemberGeneric gen)
     * Deletes an element in the min-heap given a member to delete.
     * Sets index to -1 to indicate that the HeapMemberGeneric is no longer in the heap.
     * Time Complexity - O(log(n))
     *
     * @param gen - the member to be deleted in the min-heap.
     */
    public void delete(HeapMemberGeneric gen) {
        int targetIdx = gen.getIndex();
        int firstIdx = 0;
        
        if (targetIdx < 0 || targetIdx >= minHeap.size()) {
            return;
        }
        
        int lastIdx = minHeap.size() - 1;
        HeapMemberGeneric lastNode = minHeap.get(lastIdx);
        
        minHeap.set(targetIdx, lastNode);
        lastNode.setIndex(targetIdx);
        
        minHeap.remove(lastIdx);
        gen.setIndex(-1);
        
        if (targetIdx < minHeap.size()) {
            int oldValue = lastNode.getValue();
            firstIdx = lastNode.getIndex();
            heapifyUp(targetIdx);
            
            if (lastNode.getIndex() == targetIdx) {
                heapifyDown(targetIdx);
                firstIdx = lastNode.getIndex() -1;
            }
        }
    }

    /**
     * changeKey(HeapMemberGeneric r, int newKey)
     * Changes the attribute value of HeapMemberGeneric s to newKey and updates the heap.
     * Time Complexity - O(log(n))
     *
     * @param r       - the HeapMemberGeneric in the heap that needs to be updated.
     * @param newKey - the new value of HeapMemberGeneric r in the heap
     */
    public void changeKey(HeapMemberGeneric r, int newKey) {
        int currentIdx = r.getIndex();
        
        if (currentIdx == -1) return;
        
        int previousValue = r.getValue();
        r.setValue(newKey);
        
        if (newKey < previousValue) {
            heapifyUp(currentIdx);
        } else {
            heapifyDown(currentIdx);
        }
    }

    /*
     *  contains(HeapMemberGeneric m)
     *  Checks if the HeapMemberGeneric m is in the heap.
     *  HeapMemberGeneric m, must have been added to the heap previously.
     *  Time Complexity - O(1)
     *
     *  @param m - the HeapMemberGeneric to check if it is in the heap.
     *
     */

    public boolean contains(HeapMemberGeneric m) {
        if(m.getIndex() == -1) return false;
        return true;
    }

    public int getSize() {
        return minHeap.size();
    }

    public String toString() {
        String output = "";
        for (int i = 0; i < minHeap.size(); i++) {
            output += "<index: " + minHeap.get(i).getIndex() + ", id: " + minHeap.get(i).getId() + ", value: " + minHeap.get(i).getValue() + ">\n";
        }
        return output;
    }


    /* Time Complexity - O(1)
     *
     * @return the minimum element of the heap.
     */

    public ArrayList<HeapMemberGeneric> toArrayList() {
        return minHeap;
    }

}