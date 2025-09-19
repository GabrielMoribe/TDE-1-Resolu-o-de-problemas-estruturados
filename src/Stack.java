


public class Stack<T> {

    private Node<T> origin;
    private int tamanho;

    private class Node<T>{
        T data;
        Node<T> next;
        Node(T data){
            this.data=data;
        }
    }

    public void push(T item){
        Node<T> newNode = new Node<>(item);
        newNode.next=origin;
        origin=newNode;
        tamanho++;
    }
    public T pop(){
        if(isEmpty()){
            return null;
        }
        T data = origin.data;
        origin = origin.next;
        tamanho--;
        return data;
    }
    public boolean isEmpty(){
        return origin == null;
    }
    public int size(){
        return tamanho;
    }
}







