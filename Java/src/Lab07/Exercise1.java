package Lab07;

public class Exercise1 {

    public double calculate(int firstNumber, char operation, int secondNumber) {

        switch (operation) {
            case '+':
                return firstNumber + secondNumber;

            case '-':
                return firstNumber - secondNumber;

            case '*':
                return firstNumber * secondNumber;

            case '/':
                if (secondNumber == 0) {
                    return -1;
                }
                return (double) firstNumber / secondNumber;

            default:
                throw new IllegalArgumentException("Invalid operation");
        }
    }

    public static void main(String[] args) {

        if (args.length != 3) {
            System.out.println("Usage: Calculator <number> <operation> <number>");
            return;
        }

        int firstNumber = Integer.parseInt(args[0]);
        char operation = args[1].charAt(0);
        int secondNumber = Integer.parseInt(args[2]);

        Exercise1 calculator = new Exercise1();

        double result = calculator.calculate(
                firstNumber,
                operation,
                secondNumber
        );

        System.out.println("Result: " + result);
    }
}
