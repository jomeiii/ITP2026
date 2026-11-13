package Lab10;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;

public class Exercise4 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Set<String> strings = new HashSet<>();

        System.out.println("Enter strings (type 'stop' to finish):");

        while (true) {
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("stop")) {
                break;
            }

            strings.add(input);
        }

        System.out.println("Original Set: " + strings);

        Iterator<String> iterator = strings.iterator();

        while (iterator.hasNext()) {
            String element = iterator.next();

            if (element.length() % 2 != 0) {
                iterator.remove();
            }
        }

        System.out.println("Set after removing odd-length strings: " + strings);
    }
}

