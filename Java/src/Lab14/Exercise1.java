package Lab14;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Exercise1 {
    public static void main(String[] args) {
        Random random = new Random();
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            numbers.add(random.nextInt(201) - 100);
        }

        System.out.println("Original numbers: " + numbers);
        System.out.println("Absolute values divisible by 3:");
        numbers.stream()
                .filter(n -> n % 3 == 0)
                .map(Math::abs)
                .forEach(System.out::println);
    }
}