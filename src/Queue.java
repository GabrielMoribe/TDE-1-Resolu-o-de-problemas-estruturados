public class Queue<T> {

    private Node<T> primeiro;
    private Node<T> ultimo;
    private int tamanho;

    private class Node<T>{
        T data;
        Node<T> next;
        Node(T data){
            this.data=data;
        }
    }

    public void enqueue(T item){
        Node<T> newNode = new Node<>(item);
        if(isEmpty()){
            primeiro=ultimo=newNode;
        }
        else{
            ultimo.next = newNode;
            ultimo = newNode;
        }
        tamanho++;
    }

    public T dequeue(){
        if(isEmpty()){
            return null;
        }
        T data = primeiro.data;
        primeiro = primeiro.next;
        if(primeiro==null){
            ultimo=null;
        }
        tamanho--;
        return data;
    }

    public boolean isEmpty(){
        return primeiro==null;
    }

    public int size(){
        return tamanho;
    }


}
