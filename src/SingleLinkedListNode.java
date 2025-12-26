public class SingleLinkedListNode {
    private Object data;
    private SingleLinkedListNode link;

    public SingleLinkedListNode(Object data) {
        this.data = data;
        this.link = null;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public SingleLinkedListNode getLink() {
        return link;
    }

    public void setLink(SingleLinkedListNode link) {
        this.link = link;
    }

    /**
     * Inserts data right after this node
     * @param data The data to insert in the list
     */
    public void insertList(Object data) {
        SingleLinkedListNode newNode = new SingleLinkedListNode(data);
        newNode.setLink(link);
        link = newNode;
    }

    /**
     * Inserts data right after this node
     * @param dataList The list of data to insert in the list
     */
    public void insertList(SingleLinkedList dataList) {
        SingleLinkedListNode nodeToInsertAfter = this;
        while (!dataList.isEmpty()) {
            nodeToInsertAfter.insertList(dataList.removeFirst());
            nodeToInsertAfter = nodeToInsertAfter.getLink();
        }
    }

    /**
     * Removes the node right after this node
     */
    public Object removeNext() {
        if (link == null) {
            return null;
        }
        Object data = link.getData();
        link = link.getLink();
        return data;
    }
}
