package mainLLDproblems.multiThreading;

import java.util.LinkedList;
import java.util.Queue;

// bounded buffer: producers wait when full, consumers wait when empty
class Buffer{
    private final Queue<String> q = new LinkedList<>();
    private final int capacity;
    Buffer(int capacity){
        this.capacity = capacity;
    }

    synchronized void produce(String message){
        while(q.size()>=capacity) {
            try{
                wait();
            }catch(InterruptedException ex){
                Thread.currentThread().interrupt();
                return;
            }
        }
        q.add(message);
//        System.out.println("thread: "+ Thread.currentThread().getName() +" produced : "+ message);
        notifyAll();
    }

    synchronized String consume(){
        while(q.isEmpty()){
            try{
                wait();
            }catch(InterruptedException ex){
                Thread.currentThread().interrupt();
                return null;
            }
        }
        String message = q.poll();
        System.out.println("thread: "+ Thread.currentThread().getName() +" consumed : "+ message);
        notifyAll();
        return message;
    }

}



public class ProducerConsumer {
    public static void main(String[] args){
        Buffer buffer = new Buffer(10);
        Thread producer1 = new Thread(()->{
            for(int i=1;i<10;i++){
                buffer.produce(Integer.toString(i));
            }
        }, "producer1");
        Thread producer2 = new Thread(()->{
            for(int i=1;i<10;i++){
                buffer.produce(Integer.toString(i));
            }
        }, "producer2");
        Thread consumer1 = new Thread(()->{
            for(int i=1;i<10;i++){
                buffer.consume();
            }
        }, "consumer1");
        Thread consumer2 = new Thread(()->{
            for(int i=1;i<10;i++){
                buffer.consume();
            }
        }, "consumer2");

        producer1.start();
        producer2.start();
        consumer2.start();
        consumer1.start();
    }
}
