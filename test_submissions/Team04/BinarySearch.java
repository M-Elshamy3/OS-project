/*
 * Binary Search Implementation
 * This class implements both iterative and recursive binary search.
 * Author: Team 04
 */
public class BinarySearch {

    /*
     * Recursive version of binary search.
     * Reordered to come first (originally second).
     */
    public int searchRecursive(int[] data, int key, int lo, int hi) {
        if (lo > hi) return -1;
        int middle = lo + (hi - lo) / 2;
        if (data[middle] == key) return middle;
        if (data[middle] < key)
            return searchRecursive(data, key, middle + 1, hi);
        return searchRecursive(data, key, lo, middle - 1);
    }

    /**
     * Iterative binary search.
     * Finds the index of the target in a sorted array.
     */
    public int search(int[] data, int key) {
        int lo = 0;
        int hi = data.length - 1;

        // Keep searching while bounds are valid
        while (lo <= hi) {
            int middle = lo + (hi - lo) / 2;

            if (data[middle] == key) {
                return middle;    // found it
            } else if (data[middle] < key) {
                lo = middle + 1;  // search right half
            } else {
                hi = middle - 1;  // search left half
            }
        }
        return -1; // element not present
    }

    // Program entry point
    public static void main(String[] args) {
        BinarySearch searcher = new BinarySearch();
        int[] nums = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        int result = searcher.search(nums, 23);
        System.out.println("Found at index: " + result);
    }
}
