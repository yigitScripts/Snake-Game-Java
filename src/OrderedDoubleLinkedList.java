public class OrderedDoubleLinkedList {
    OrderedDoubleLinkedListNode head;
    OrderedDoubleLinkedListNode tail;

    public OrderedDoubleLinkedListNode getHead() {
        return head;
    }

    public OrderedDoubleLinkedListNode getTail() {
        return tail;
    }

    public OrderedDoubleLinkedList() {
        head = null;
        tail = null;
    }

    public void add(OrderedDoubleLinkedListNode node) {
        if (head == null) {
            head = node;
            tail = node;
            return;
        }
        if (node.getOrderingValue() > head.getOrderingValue()) {
            node.setNext(head);
            head.setPrev(node);
            head = node;
            return;
        }
        if (node.getOrderingValue() < tail.getOrderingValue()) {
            node.setPrev(tail);
            tail.setNext(node);
            tail = node;
            return;
        }
        OrderedDoubleLinkedListNode temp = head;
        while (temp.getNext() != null && temp.getNext().getOrderingValue() > node.getOrderingValue()) {
            temp = temp.getNext();
        }
        node.setNext(temp.getNext());
        node.setPrev(temp);
        temp.setNext(node);
        if (temp.getNext() != null) {
            temp.getNext().setPrev(node);
        }
    }

    public void removeLast() {
        tail = tail.getPrev();
        tail.setNext(null);
    }

    public int size() {
        if (head == null) {
            return 0;
        }
        int size = 0;
        OrderedDoubleLinkedListNode temp = head;
        while (temp != null) {
            size++;
            temp = temp.getNext();
        }
        return size;
    }
}
