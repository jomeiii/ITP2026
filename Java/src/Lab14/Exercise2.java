package Lab14;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Exercise2 {
    public static void main(String[] args) {
        Random random = new Random();
        List<String> strings = new ArrayList<>();

        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

        for (int i = 0; i < 10; i++) {
            int length = random.nextInt(10) + 1;
            StringBuilder sb = new StringBuilder();

            for (int j = 0; j < length; j++) {
                sb.append(characters.charAt(random.nextInt(characters.length())));
            }

            strings.add(sb.toString());
        }

        strings.addAll(new ArrayList<>(strings));

        System.out.println("Original list: " + strings);

        List<String> result = strings.stream()
                .distinct()
                .filter(s -> !s.isEmpty())
                .filter(s -> s.matches("[a-zA-Z]+"))
                .sorted()
                .toList();

        System.out.println("Result: " + result);
    }
}