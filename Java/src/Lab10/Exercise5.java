package Lab10;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Exercise5 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> map = new HashMap<>();

        System.out.println("Enter strings (type 'stop' to finish):");

        while (true) {
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("stop")) {
                break;
            }

            map.put(input, map.getOrDefault(input, 0) + 1);
        }

        boolean hasDuplicates = false;

        System.out.println("\nRepeated values:");

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (entry.getValue() > 1) {
                System.out.println(entry.getKey() + " - " + entry.getValue() + " times");
                hasDuplicates = true;
            }
        }

        if (!hasDuplicates) {
            System.out.println("No repeated values found");
        }
    }
}
