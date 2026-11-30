package mainLLDproblems.multiThreading;


class EvenOddConsumer{
    volatile int count = 0;
    void print() throws InterruptedException {
        while(count<=10){
            synchronized (this){
                while((count%2==1 && Thread.currentThread().getName().equals("even")) ||(count%2==0 && Thread.currentThread().getName().equals("odd"))){
                    wait();
                }
                System.out.println("thread is: "+ Thread.currentThread().getName() +" number is: "+ count);
                count++;
                if(count>10) break;


                notifyAll();
            }
        }
    }
}

public class EvenOdd {
    public static void main(String[] args){
        EvenOddConsumer evenOddConsumer = new EvenOddConsumer();
        Thread evenThread = new Thread(()->{
            try {
                evenOddConsumer.print();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "even");
        Thread oddThread = new Thread(()->{
            try {
                evenOddConsumer.print();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "odd");
        evenThread.start();
        oddThread.start();
    }
}
