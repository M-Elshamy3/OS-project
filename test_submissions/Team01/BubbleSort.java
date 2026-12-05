// BubbleSort implementation
public class BubbleSort {

    // Sorts an array using bubble sort algorithm
    public void sort(int[] array) {
        int length = array.length;
        boolean swapped;
        for (int i = 0; i < length - 1; i++) {
            swapped = false;
            for (int j = 0; j < length - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    // Swap elements
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    public void printArray(int[] array) {
        for (int value : array) {
            System.out.print(value + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        BubbleSort sorter = new BubbleSort();
        int[] data = {64, 34, 25, 12, 22, 11, 90};
        System.out.println("Before sorting:");
        sorter.printArray(data);
        sorter.sort(data);
        System.out.println("After sorting:");
        sorter.printArray(data);
    }
}
