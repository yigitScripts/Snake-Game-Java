public class CircularQueue {
    private int front = 0;
    private int rear = -1;
    private final Object[] objects;

    public CircularQueue(int capacity) {
        objects = new Object[capacity];
    }

    public void enqueue(Object object) {
        if (isFull()) {
            System.err.println("Queue is full");
            return;
        }
        rear = (rear + 1) % objects.length;
        objects[rear] = object;
    }

    public Object dequeue() {
        if (isEmpty()) {
            System.err.println("Queue is empty");
            return null;
        }
        Object object = objects[front];
        objects[front] = null;
        front = (front + 1) % objects.length;
        return object;
    }

    public Object peek() {
        if (isEmpty()) {
            System.err.println("Queue is empty");
            return null;
        }
        return objects[front];
    }

    public boolean isFull() {
        return front == (rear + 1) % objects.length
                && objects[front] != null
                && objects[rear] != null;
    }

    public boolean isEmpty() {
        return objects[front] == null;
    }

    public int size() {
        if (isFull()) {
            return objects.length;
        }
        return (objects.length + rear - front + 1) % objects.length;
    }
}
