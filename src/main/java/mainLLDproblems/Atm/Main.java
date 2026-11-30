package mainLLDproblems.Atm;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

class Account{
    int balance;
    Account(int balance){
        this.balance = balance;
    }
}

class Card{
    String number;
    String pin;
    Account account;
    Card(String number, String pin, Account account){
        this.number = number;
        this.pin = pin;
        this.account = account;
    }
}

// holds the notes inside the machine, highest denomination first
class CashDispenser{
    private final Map<Integer, Integer> notes = new TreeMap<>(Collections.reverseOrder());

    void addNotes(int denomination, int count){
        notes.merge(denomination, count, Integer::sum);
    }

    // greedy: use the biggest notes first. returns null if the exact amount can't be made
    Map<Integer, Integer> plan(int amount){
        Map<Integer, Integer> result = new LinkedHashMap<>();
        for(Map.Entry<Integer, Integer> e : notes.entrySet()){
            int use = Math.min(amount / e.getKey(), e.getValue());
            if(use > 0){
                result.put(e.getKey(), use);
                amount -= use * e.getKey();
            }
        }
        return amount == 0 ? result : null;
    }

    void dispense(Map<Integer, Integer> plan){
        for(Map.Entry<Integer, Integer> e : plan.entrySet()){
            notes.merge(e.getKey(), -e.getValue(), Integer::sum);
        }
        System.out.println("Dispensed: " + plan);
    }
}

interface AtmState{
    default void insertCard(Card card){System.out.println("Not Allowed");}
    default void enterPin(String pin){System.out.println("Not Allowed");}
    default void checkBalance(){System.out.println("Not Allowed");}
    default void withdraw(int amount){System.out.println("Not Allowed");}
    default void ejectCard(){System.out.println("Not Allowed");}
}

class IdleState implements AtmState{
    AtmMachine machine;
    IdleState(AtmMachine atmMachine){
        machine=atmMachine;
    }
    public void insertCard(Card card){
        machine.card = card;
        machine.wrongAttempts = 0;
        System.out.println("Card inserted, enter pin");
        machine.setState(machine.hasCardState);
    }
}

class HasCardState implements AtmState{
    AtmMachine machine;
    HasCardState(AtmMachine atmMachine){
        machine=atmMachine;
    }
    public void enterPin(String pin){
        if(machine.card.pin.equals(pin)){
            System.out.println("Pin correct");
            machine.setState(machine.authenticatedState);
            return;
        }
        machine.wrongAttempts++;
        System.out.println("Wrong pin");
        if(machine.wrongAttempts == 3){
            System.out.println("Too many wrong attempts");
            ejectCard();
        }
    }
    public void ejectCard(){
        machine.card = null;
        System.out.println("Card ejected");
        machine.setState(machine.idleState);
    }
}

class AuthenticatedState implements AtmState{
    AtmMachine machine;
    AuthenticatedState(AtmMachine atmMachine){
        machine=atmMachine;
    }
    public void checkBalance(){
        System.out.println("Balance: " + machine.card.account.balance);
    }
    public void withdraw(int amount){
        Account account = machine.card.account;
        if(amount <= 0){
            System.out.println("Invalid amount");
            return;
        }
        if(amount > account.balance){
            System.out.println("Insufficient balance");
            return;
        }
        Map<Integer, Integer> plan = machine.dispenser.plan(amount);
        if(plan == null){
            System.out.println("ATM cannot dispense this amount");
            return;
        }
        account.balance -= amount;
        machine.dispenser.dispense(plan);
    }
    public void ejectCard(){
        machine.card = null;
        System.out.println("Card ejected");
        machine.setState(machine.idleState);
    }
}

class AtmMachine{
    AtmState idleState = new IdleState(this);
    AtmState hasCardState = new HasCardState(this);
    AtmState authenticatedState = new AuthenticatedState(this);
    AtmState state = idleState;

    Card card;
    int wrongAttempts;
    CashDispenser dispenser = new CashDispenser();

    void setState(AtmState state){
        this.state = state;
    }

    void insertCard(Card card){ state.insertCard(card); }
    void enterPin(String pin){ state.enterPin(pin); }
    void checkBalance(){ state.checkBalance(); }
    void withdraw(int amount){ state.withdraw(amount); }
    void ejectCard(){ state.ejectCard(); }
}

public class Main {
    public static void main(String[] args) {
        AtmMachine atm = new AtmMachine();
        atm.dispenser.addNotes(2000, 2);
        atm.dispenser.addNotes(500, 5);
        atm.dispenser.addNotes(100, 10);

        Card card = new Card("1111", "1234", new Account(10000));

        atm.withdraw(500);          // no card yet
        atm.insertCard(card);
        atm.withdraw(500);          // pin not entered yet
        atm.enterPin("0000");       // wrong
        atm.enterPin("1234");       // correct
        atm.checkBalance();
        atm.withdraw(2700);         // 2000 + 500 + 100 + 100
        atm.withdraw(50);           // no 50 notes
        atm.withdraw(20000);        // more than balance
        atm.checkBalance();
        atm.ejectCard();

        // 3 wrong pins eject the card
        atm.insertCard(card);
        atm.enterPin("1");
        atm.enterPin("2");
        atm.enterPin("3");
        atm.checkBalance();         // back to idle
    }
}
