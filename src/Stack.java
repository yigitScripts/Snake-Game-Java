public class Stack {
    private int top = -1;
    private final Object[] elements;

    public Stack(int capacity) {
        elements = new Object[capacity];
    }

    public void push(Object element) {
        if (isFull()) {
            System.out.println("Stack is full");
            return;
        }
        elements[++top] = element;
    }

    public Object pop() {
        if (isEmpty()) {
            System.out.println("Stack is empty");
            return null;
        }
        Object element = elements[top];
        elements[top--] = null;
        return element;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == elements.length - 1;
    }

    public int size() {
        return top + 1;
    }

    public Object peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty");
            return null;
        }
        return elements[top];
    }
}
