package Lab10.Exercise1;

enum Color{
    RED, GREEN, BLUE;
    private Color(){
        System.out.println("Constructor called for : " + this.toString());
    }

    public void colorInfo(){
        System.out.println("Universal color");
    }
}

public class Program {
    static void main() {
        VendingMachine machine = new VendingMachine();
        machine.ChooseADrink();
    }
}
