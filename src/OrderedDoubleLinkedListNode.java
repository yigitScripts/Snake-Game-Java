public class OrderedDoubleLinkedListNode {
    private int orderingValue;
    private Object data;
    private OrderedDoubleLinkedListNode next;
    private OrderedDoubleLinkedListNode prev;

    public OrderedDoubleLinkedListNode(int orderingValue, Object data) {
        this.orderingValue = orderingValue;
        this.data = data;
        this.next = null;
        this.prev = null;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public OrderedDoubleLinkedListNode getNext() {
        return next;
    }

    public void setNext(OrderedDoubleLinkedListNode next) {
        this.next = next;
    }

    public OrderedDoubleLinkedListNode getPrev() {
        return prev;
    }

    public void setPrev(OrderedDoubleLinkedListNode prev) {
        this.prev = prev;
    }

    public Object remove() {
        if (prev != null) {
            prev.setNext(next);
        }
        if (next != null) {
            next.setPrev(prev);
        }
        return data;
    }

    public int getOrderingValue() {
        return orderingValue;
    }

    public void setOrderingValue(int orderingValue) {
        this.orderingValue = orderingValue;
    }
}
