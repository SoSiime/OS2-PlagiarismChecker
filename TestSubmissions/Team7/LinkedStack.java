public class LinkedStack<T> {
    private class Node {
        T value;
        Node next;

        Node(T value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node head;
    private int size;

    public void push(T item) {
        head = new Node(item, head);
        size++;
    }

    public T pop() {
        if (head == null) {
            throw new RuntimeException("Stack is empty");
        }
        T v = head.value;
        head = head.next;
        size--;
        return v;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public static void main(String[] args) {
        LinkedStack<String> st = new LinkedStack<>();
        st.push("one");
        st.push("two");
        st.push("three");
        while (!st.isEmpty()) {
            System.out.println(st.pop());
        }
    }
}
