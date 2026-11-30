package mainLLDproblems.Atm;


interface AtmState{
    default void insertCard(){System.out.println("Not Allowed");}
}
class IdleState implements AtmState{
    AtmMachine machine;
    IdleState(AtmMachine atmMachine){
        machine=atmMachine;
    }
    public void insertCard(){

    }
}
class AtmMachine{

}
public class Main {
}
