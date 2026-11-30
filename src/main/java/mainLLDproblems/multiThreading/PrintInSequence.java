package mainLLDproblems.multiThreading;

// N threads print 1, 2, 3, ..., N, 1, 2, 3, ... in order
class SequencePrinter{
    private final int n;
    private int turn = 1;     // id of the thread that should print next

    SequencePrinter(int n){
        this.n = n;
    }

    synchronized void print(int id) throws InterruptedException {
        while(turn != id){
            wait();           // not my turn
        }
        System.out.println("thread " + id + " printed " + id);
        turn = turn % n + 1;  // pass the turn to the next thread, N wraps back to 1
        notifyAll();
    }
}

public class PrintInSequence {
    public static void main(String[] args){
        int n = 3;
        int rounds = 4;       // every thread prints "rounds" times, so the sequence ends cleanly
        SequencePrinter printer = new SequencePrinter(n);

        for(int i = 1; i <= n; i++){
            int id = i;
            new Thread(()->{
                try {
                    for(int r = 0; r < rounds; r++){
                        printer.print(id);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "t" + id).start();
        }
    }
}
