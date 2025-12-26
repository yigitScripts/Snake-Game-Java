public class SingleLinkedList {
    private SingleLinkedListNode head;

    public SingleLinkedList() {
        head = null;
    }

    public SingleLinkedListNode getHead() {
        return head;
    }

    /**
     * Inserts data as the head of the linked list
     * @param data The data to insert
     */
    public void addFirst(Object data) {
        SingleLinkedListNode newNode = new SingleLinkedListNode(data);
        newNode.setLink(head);
        head = newNode;
    }

    /**
     * Inserts data at the end of the linked list
     * @param data The data to insert
     */
    public void addLast(Object data) {
        SingleLinkedListNode newNode = new SingleLinkedListNode(data);
        if (head == null) {
            head = newNode;
            return;
        }
        SingleLinkedListNode current = head;
        while (current.getLink() != null) {
            current = current.getLink();
        }
        current.setLink(newNode);
    }

    /**
     * Removes the first element from the linked list and returns it
     * @return The element that was removed
     */
    public Object removeFirst() {
        if (head == null) {
            return null;
        }
        SingleLinkedListNode previousHead = head;
        head = head.getLink();
        return previousHead.getData();
    }

    /**
     * Removes the last element from the linked list and returns it
     * @return The element that was removed
     */
    public Object removeLast() {
        if (head == null) {
            return null;
        }
        if (head.getLink() == null) {
            Object result = head.getData();
            head = null;
            return result;
        }
        SingleLinkedListNode current = head.getLink();
        SingleLinkedListNode currentPrev = head;
        while (current.getLink() != null) {
            currentPrev = current;
            current = current.getLink();
        }
        Object prevLast = current.getData();
        currentPrev.setLink(null);
        return prevLast;
    }

    public Object getLast() {
        if (head == null) {
            return null;
        }
        SingleLinkedListNode current = head;
        while (current.getLink() != null) {
            current = current.getLink();
        }
        return current.getData();
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        int count = 0;
        SingleLinkedListNode temp = head;
        while (temp != null) {
            if (temp.getData() != null) {
                count++;
            }
            temp = temp.getLink();
        }
        return count;
    }

    public void removeAll(Object data) {
        SingleLinkedListNode current = head;
        // Remove from front
        while (current != null && (((current.getData() == null) && (data == null)) || current.getData().equals(data))) {
            removeFirst();
            current = head;
        }
        // Remove anything left
        if (current == null) {
            return;
        }
        while (current.getLink() != null) {
            if (((current.getLink().getData() == null) && (data == null)) || current.getLink().getData().equals(data)) {
                current.setLink(current.getLink().getLink());
            } else {
                current = current.getLink();
            }
        }
    }
}
