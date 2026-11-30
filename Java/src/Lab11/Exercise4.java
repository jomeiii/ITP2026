package Lab11;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class Exercise4 {
    public static void main(String[] args) {
        try {
            System.out.println(divideFromFile());
        } catch (IOException e) {
            System.out.println("Program has executed with error: " + e.getMessage());

            Throwable[] suppressed = e.getSuppressed();
            if (suppressed.length > 0) {
                System.out.println("Suppressed exceptions:");
                for (Throwable suppressedEx : suppressed) {
                    System.out.println("  - " + suppressedEx.getClass().getSimpleName() + ": " + suppressedEx.getMessage());
                }
            }
        }
    }

    private static double divideFromFile() throws IOException {
        try(FileInputStream in = new FileInputStream("/Users/stepandresvyannikov/Documents/ITP2026/Java/src/Lab11/input_exercise4.txt")) {
            byte[] buffer = new byte[in.available()];
            in.read(buffer, 0, buffer.length);

            String[] input = new String(buffer).split(" ");
            double a = Integer.parseInt(input[0]);
            double b = Integer.parseInt(input[1]);

            return a / b;
        } catch(FileNotFoundException e) {
            System.out.println("input file does not found");
            FileNotFoundException newException = new FileNotFoundException(e.getMessage());
            newException.addSuppressed(e);
            throw newException;
        } catch(NumberFormatException e) {
            System.out.println("error during parsing integer");
            NumberFormatException newException = new NumberFormatException(e.getMessage());
            newException.addSuppressed(e);
            throw newException;
        } catch(ArrayIndexOutOfBoundsException e) {
            System.out.println("file has less than two integers");
            ArrayIndexOutOfBoundsException newException = new ArrayIndexOutOfBoundsException(e.getMessage());
            newException.addSuppressed(e);
            throw newException;
        } catch(ArithmeticException e) {
            System.out.println("divide by zero");
            ArithmeticException newException = new ArithmeticException(e.getMessage());
            newException.addSuppressed(e);
            throw newException;
        } catch(IOException e) {
            System.out.println("error during I/O operations");
            IOException newException = new IOException(e.getMessage());
            newException.addSuppressed(e);
            throw newException;
        } catch(Exception e) {
            System.out.println(e.getMessage());
            RuntimeException newException = new RuntimeException("unknown error");
            newException.addSuppressed(e);
            throw newException;
        }
    }
}
