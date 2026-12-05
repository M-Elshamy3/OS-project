public class BinarySearch {

    // Performs iterative binary search
    public int search(int[] array, int target) {
        int low = 0;
        int high = array.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (array[mid] == target) {
                return mid;
            } else if (array[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1; // not found
    }

    // Recursive binary search
    public int searchRecursive(int[] array, int target, int low, int high) {
        if (low > high) return -1;
        int mid = low + (high - low) / 2;
        if (array[mid] == target) return mid;
        if (array[mid] < target)
            return searchRecursive(array, target, mid + 1, high);
        return searchRecursive(array, target, low, mid - 1);
    }

    public static void main(String[] args) {
        BinarySearch bs = new BinarySearch();
        int[] sorted = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        int idx = bs.search(sorted, 23);
        System.out.println("Found at index: " + idx);
    }
}
