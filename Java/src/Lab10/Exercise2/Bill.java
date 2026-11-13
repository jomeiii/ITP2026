package Lab10.Exercise2;

public class Bill {
    private String name;
    private int id;
    private int amount;

    private boolean isPaid;


    public Bill(String name, int id, int amount) {
        this.name = name;
        this.id = id;
        this.amount = amount;

        isPaid = false;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getAmount() {
        return amount;
    }

    public boolean getIsPaid() {
        return isPaid;
    }

    public boolean pay() {
        if (isPaid) {
            return false;
        } else {
            isPaid = true;
            return true;
        }
    }
}
