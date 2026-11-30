package mainLLDproblems.splitWise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

enum TransactionType{
    EXPENSE, SETTLE
}
enum SplitType{
    EQUAL, PERCENTAGE, EXACT
}
class User{
    String id;
    String name;

    public User(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }
}

class Group{
    String id;
    List<User> users = new ArrayList<>();
    Group(List<User> users){
        this.id = UUID.randomUUID().toString();
        this.users = users;
    }
}

class Transaction{
    String id;
    String paid_by;
    Integer amountPaid;
    SplitType splitType;
    List<Split> splits;
    String groupId;
    public Transaction(String paid_by, Integer amountPaid, SplitType splitType, List<Split> splits, String groupId) {
        this.paid_by = paid_by;
        this.amountPaid = amountPaid;
        this.splitType = splitType;
        this.splits = splits;
        this.groupId = groupId;
    }
}

class Split{
    String userId;
    Integer amount;

    public Split(String userId, Integer amount) {
        this.userId = userId;
        this.amount = amount;
    }
}

class SplitWiseService{
    Map<String, User> users = new HashMap<>();
    Map<String, Group> groups = new HashMap<>();
    // groupId -> (from -> (to -> amount)); positive = "from" owes "to"
    Map<String, Map<String, Map<String, Integer>>> groupBalances = new HashMap<>();
    // overall across all groups
    Map<String, Map<String, Integer>> overallBalances = new HashMap<>();

    User addUser(String name){
        User u = new User(name);
        users.put(u.id, u);
        return u;
    }

    Group createGroup(List<User> members){
        Group g = new Group(members);
        groups.put(g.id, g);
        groupBalances.put(g.id, new HashMap<>());
        return g;
    }

    void addExpense(Transaction t){
        int total = t.amountPaid;
        for (Split s : t.splits){
            int share;
            if (t.splitType == SplitType.EQUAL) share = total / t.splits.size();
            else if (t.splitType == SplitType.PERCENTAGE) share = total * s.amount / 100;
            else share = s.amount;
            if (!s.userId.equals(t.paid_by)) {
                updateBalance(t.groupId, s.userId, t.paid_by, share);
            }
        }
    }

    // "from" pays "to" back
    void settle(String groupId, String from, String to, int amount){
        updateBalance(groupId, to, from, amount);
    }

    private void updateBalance(String groupId, String from, String to, int amount){
        add(groupBalances.get(groupId), from, to, amount);
        add(overallBalances, from, to, amount);
    }

    private void add(Map<String, Map<String, Integer>> m, String from, String to, int amount){
        m.computeIfAbsent(from, k -> new HashMap<>()).merge(to, amount, Integer::sum);
        m.computeIfAbsent(to, k -> new HashMap<>()).merge(from, -amount, Integer::sum);
    }

    void showGroupBalances(String groupId){
        System.out.println("Group " + groupId.substring(0, 4) + ":");
        show(groupBalances.get(groupId));
    }

    void showOverallBalances(){
        System.out.println("Overall:");
        show(overallBalances);
    }

    void simplifyGroup(String groupId){
        System.out.println("Simplified group " + groupId.substring(0, 4) + ":");
        simplify(groupBalances.get(groupId));
    }

    void simplifyOverall(){
        System.out.println("Simplified overall:");
        simplify(overallBalances);
    }

    private void simplify(Map<String, Map<String, Integer>> balances){
        // net balance per user: positive = gets money, negative = owes money
        Map<String, Integer> net = new HashMap<>();
        for (String from : balances.keySet()){
            for (int amt : balances.get(from).values()){
                net.merge(from, -amt, Integer::sum);
            }
        }

        PriorityQueue<Map.Entry<String, Integer>> credit = new PriorityQueue<>((x, y) -> y.getValue() - x.getValue());
        PriorityQueue<Map.Entry<String, Integer>> debt = new PriorityQueue<>((x, y) -> y.getValue() - x.getValue());
        for (Map.Entry<String, Integer> e : net.entrySet()){
            if (e.getValue() > 0) credit.add(Map.entry(e.getKey(), e.getValue()));
            else if (e.getValue() < 0) debt.add(Map.entry(e.getKey(), -e.getValue()));
        }

        if (credit.isEmpty()) System.out.println("All settled");
        while (!credit.isEmpty() && !debt.isEmpty()){
            Map.Entry<String, Integer> c = credit.poll();
            Map.Entry<String, Integer> d = debt.poll();
            int amt = Math.min(c.getValue(), d.getValue());
            System.out.println(users.get(d.getKey()).name + " pays " + users.get(c.getKey()).name + " " + amt);
            if (c.getValue() > amt) credit.add(Map.entry(c.getKey(), c.getValue() - amt));
            if (d.getValue() > amt) debt.add(Map.entry(d.getKey(), d.getValue() - amt));
        }
    }

    private void show(Map<String, Map<String, Integer>> m){
        boolean any = false;
        for (String from : m.keySet()){
            for (Map.Entry<String, Integer> e : m.get(from).entrySet()){
                if (e.getValue() > 0){
                    System.out.println(users.get(from).name + " owes " + users.get(e.getKey()).name + " " + e.getValue());
                    any = true;
                }
            }
        }
        if (!any) System.out.println("All settled");
    }
}

public class Main {
    public static void main(String[] args) {
        SplitWiseService service = new SplitWiseService();
        User a = service.addUser("A");
        User b = service.addUser("B");
        User c = service.addUser("C");

        Group g1 = service.createGroup(List.of(a, b, c));
        Group g2 = service.createGroup(List.of(a, b));

        // A pays 300 in g1, split equally among A, B, C
        service.addExpense(new Transaction(a.id, 300, SplitType.EQUAL,
                List.of(new Split(a.id, 0), new Split(b.id, 0), new Split(c.id, 0)), g1.id));

        // B pays 100 in g2, exact split: A 70, B 30
        service.addExpense(new Transaction(b.id, 100, SplitType.EXACT,
                List.of(new Split(a.id, 70), new Split(b.id, 30)), g2.id));

        service.showGroupBalances(g1.id);
        service.showGroupBalances(g2.id);
        service.showOverallBalances();

        System.out.println("--- B settles 100 with A in g1 ---");
        service.settle(g1.id, b.id, a.id, 100);
        service.showGroupBalances(g1.id);
        service.showOverallBalances();
        // chain: in g3, A pays 100 for B, then B pays 100 for C -> B owes A 100, C owes B 100
        Group g3 = service.createGroup(List.of(a, b, c));
        service.addExpense(new Transaction(a.id, 100, SplitType.EXACT,
                List.of(new Split(b.id, 100)), g3.id));
        service.addExpense(new Transaction(b.id, 100, SplitType.EXACT,
                List.of(new Split(c.id, 100)), g3.id));
        System.out.println("--- chain in g3 ---");
        service.showGroupBalances(g3.id);
        service.simplifyGroup(g3.id);
        service.simplifyOverall();
    }
}
