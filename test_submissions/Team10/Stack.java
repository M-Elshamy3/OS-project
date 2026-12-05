/**
 * Stack data structure implementation.
 * Supports push, pop, peek operations.
 * Added: reverse and clear methods.
 */
public class Stack {

    private int[] arr;
    private int tp;
    private int cap;

    public Stack(int cap) {
        this.cap = cap;
        this.arr = new int[cap];
        this.tp = -1;
    }

    public void push(int val) {
        if (isFull()) {
            System.out.println("Stack overflow!");
            return;
        }
        arr[++tp] = val;
    }

    public int pop() {
        if (isEmpty()) {
            System.out.println("Stack underflow!");
            return -1;
        }
        return arr[tp--];
    }

    public int peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty!");
            return -1;
        }
        return arr[tp];
    }

    public boolean isEmpty() {
        return tp == -1;
    }

    public boolean isFull() {
        return tp == cap - 1;
    }

    public int size() {
        return tp + 1;
    }

    // Extra method not in original
    public void clear() {
        tp = -1;
    }

    // Extra method not in original
    public void reverse() {
        int left = 0;
        int right = tp;
        while (left < right) {
            int tmp = arr[left];
            arr[left] = arr[right];
            arr[right] = tmp;
            left++;
            right--;
        }
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("Stack is empty");
            return;
        }
        System.out.print("Stack: ");
        for (int i = tp; i >= 0; i--) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        Stack stk = new Stack(10);
        stk.push(10);
        stk.push(20);
        stk.push(30);
        stk.display();
        System.out.println("Pop: " + stk.pop());
        System.out.println("Peek: " + stk.peek());
        System.out.println("Size: " + stk.size());
        stk.display();
    }
}
