// Bubble Sort — renamed variables version
public class BubbleSort {

    public void sort(int[] arr) {
        int n = arr.length;
        boolean flag;
        for (int x = 0; x < n - 1; x++) {
            flag = false;
            for (int y = 0; y < n - x - 1; y++) {
                if (arr[y] > arr[y + 1]) {
                    int t = arr[y];
                    arr[y] = arr[y + 1];
                    arr[y + 1] = t;
                    flag = true;
                }
            }
            if (!flag) break;
        }
    }

    public void printArray(int[] arr) {
        for (int val : arr) {
            System.out.print(val + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        BubbleSort bs = new BubbleSort();
        int[] numbers = {64, 34, 25, 12, 22, 11, 90};
        System.out.println("Before sorting:");
        bs.printArray(numbers);
        bs.sort(numbers);
        System.out.println("After sorting:");
        bs.printArray(numbers);
    }
}
