package Lab10.Exercise3;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AnimalList {
    private List<String> animals = new ArrayList<>();

    public void addAnimal(Scanner scanner) {
        System.out.println("Enter animal name:");
        String animal = scanner.nextLine();

        animals.add(animal);
        System.out.println("Animal successfully added");
    }

    public void removeAnimal(Scanner scanner) {
        System.out.println("Enter animal name to remove:");
        String animal = scanner.nextLine();

        if (animals.remove(animal)) {
            System.out.println("Animal successfully removed");
        } else {
            System.out.println("Animal not found");
        }
    }

    public void updateAnimal(Scanner scanner) {
        displayAnimals();

        System.out.println("Enter index of animal to update:");
        int index = Integer.parseInt(scanner.nextLine());

        if (index < 0 || index >= animals.size()) {
            System.out.println("Invalid index");
            return;
        }

        System.out.println("Enter new animal name:");
        String newAnimal = scanner.nextLine();

        animals.set(index, newAnimal);
        System.out.println("Animal successfully updated");
    }

    public void displayAnimals() {
        System.out.println("List of animals:");

        if (animals.isEmpty()) {
            System.out.println("List is empty");
            return;
        }

        for (int i = 0; i < animals.size(); i++) {
            System.out.println(i + ". " + animals.get(i));
        }
    }

    public void run(Scanner scanner) {
        boolean running = true;

        while (running) {
            System.out.println("""
                    Choose action:
                    #1 Add animal
                    #2 Remove animal
                    #3 Update animal
                    #4 Display animals
                    #5 Exit
                    """);

            switch (scanner.nextLine()) {
                case "1":
                    addAnimal(scanner);
                    break;
                case "2":
                    removeAnimal(scanner);
                    break;
                case "3":
                    updateAnimal(scanner);
                    break;
                case "4":
                    displayAnimals();
                    break;
                case "5":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid input");
            }
        }
    }
}
