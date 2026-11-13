package Lab10.Exercise1;

import java.util.Scanner;

enum Drink {
    DOBRI_COLA(5), DOBRI_LIME(15), DOBRI_APELSIN(25);

    Drink(int value) {
        this.value = value;
    }

    private final int value;

    public int getValue() {
        return value;
    }
}

enum Money {
    ONE(1), FIVE(5), TEN(10);

    Money(int denomination) {
        this.denomination = denomination;
    }

    private final int denomination;

    public int getDenomination() {
        return denomination;
    }
}

public class VendingMachine {
    private Drink choseOfCustomer;

    public void ChooseADrink() {
        PrintDrinks();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter number of the drink you prefer");
        int index = scanner.nextInt();
        Drink[] drinks = Drink.values();
        if (index < 1 || index > drinks.length){
            System.out.println("Invalid index of drink");
            return;
        }

        choseOfCustomer = drinks[index - 1];

        System.out.println("Enter deposit money to make a purchase");
        float deposit = scanner.nextFloat();
        if (deposit < 0){
            System.out.println("Deposit cannot be negative");
            return;
        }
        else if (deposit < choseOfCustomer.getValue()){
            System.out.println("Not enough money");
            return;
        }

        float change = deposit - choseOfCustomer.getValue();
        int returnMoney = 0;
        Money[] money = Money.values();
        for (int i = money.length - 1; i >= 0; i--){
            while (change >= money[i].getDenomination()){
                change -= money[i].getDenomination();
                returnMoney += money[i].getDenomination();
            }
        }
        System.out.println("Here is your change: " + returnMoney);
        System.out.println("Unfortunately, we cannot return: " + change + "$");
    }

    private void PrintDrinks() {
        int i = 0;
        for (Drink d : Drink.values()) {
            System.out.println("#" + ++i + " " + d + "; Cost: " + d.getValue() + "$");
        }
    }
}
