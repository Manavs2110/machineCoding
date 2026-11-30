package mainLLDproblems.VendingMachine;

import java.util.HashMap;
import java.util.Map;

class Item {
    String name;
    int price;
    int quantity;

    Item(String name, int price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
}

interface VendingState{
    default void insertCoin(int amount){System.out.println("not allowed");}
    default void selectProduct(String code){System.out.println("not allowed");}
    default void dispense(){System.out.println("not allowed");}
    default void cancel(){System.out.println("not allowed");}
}
class IdleState implements VendingState{
    VendingMachine machine;
    IdleState(VendingMachine vendingMachine){
        machine = vendingMachine;
    }
    public void insertCoin(int amount){
        machine.balance+=amount;
        System.out.println("Balance = " + machine.balance);
        machine.state = machine.hasCoin;
    }
}
class HasCoin implements VendingState{
    VendingMachine machine;
    HasCoin(VendingMachine vendingMachine){
        machine = vendingMachine;
    }
    public void insertCoin(int amount){
        machine.balance+=amount;
        System.out.println("Balance = " + machine.balance);
    }
    public void selectProduct(String code){
        Item item = machine.itemMap.get(code);
        if(item == null || item.quantity == 0){
            System.out.println("Item out of Stock");
            return;
        }
        if(item.price>machine.balance){
            System.out.println("need more : "+(item.price- machine.balance));
            return;
        }
        machine.selectedProduct = item;
        machine.state = machine.dispenseProduct;
        machine.state.dispense();
    }
    public void cancel() {
        System.out.println("Refunded " + machine.balance);
        machine.balance = 0;
        machine.state = machine.idleState;
    }
}
class DispenseProduct implements VendingState{
    VendingMachine machine;
    DispenseProduct(VendingMachine vendingMachine){
        machine = vendingMachine;
    }

    public void dispense() {
        machine.balance = machine.balance-machine.selectedProduct.price;
        machine.selectedProduct.quantity--;
        System.out.println("Order Dispensed");
        System.out.println("Change " + machine.balance);
        machine.balance = 0;
        machine.state = machine.isEmpty() ? machine.soldOut : machine.idleState;
    }
}
class SoldOut implements VendingState{
    public void insertCoin(int amount){
        System.out.println("Sold out, returned " + amount);
    }
}
class VendingMachine{
    Map<String, Item> itemMap = new HashMap<>();
    int balance=0;
    Item selectedProduct;
    VendingState idleState = new IdleState(this);
    VendingState hasCoin = new HasCoin(this);
    VendingState dispenseProduct = new DispenseProduct(this);
    VendingState soldOut = new SoldOut();
    VendingState state = soldOut;   // empty at start

    void addItem(String code, String name, int price, int quantity){
        itemMap.put(code, new Item(name, price, quantity));
        if(state == soldOut) state = idleState;
    }
    boolean isEmpty(){
        for(Item item : itemMap.values()){
            if(item.quantity > 0) return false;
        }
        return true;
    }
    void insertCoin(int amount){ state.insertCoin(amount); }
    void selectProduct(String code){ state.selectProduct(code); }
    void cancel(){ state.cancel(); }
}



public class Main {
    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();
        machine.addItem("A1", "Coke", 40, 2);
        machine.addItem("A2", "Chips", 20, 1);

        machine.selectProduct("A1");   // not allowed, no money
        machine.insertCoin(30);
        machine.selectProduct("A1");   // need 10 more
        machine.insertCoin(20);
        machine.selectProduct("A1");   // dispense, change 10
        machine.insertCoin(50);
        machine.selectProduct("A2");   // dispense, change 30
        machine.insertCoin(10);
        machine.selectProduct("A2");   // chips sold out
        machine.cancel();              // refund 10
        machine.insertCoin(40);
        machine.selectProduct("A1");   // last coke -> machine sold out
        machine.insertCoin(10);       // rejected
        machine.addItem("A3", "Water", 10, 5);   // restock -> back to noCoin
        machine.insertCoin(10);
        machine.selectProduct("A3");
    }
}
