package Lab11;

import java.io.*;

public class Exercise3 {
    public static void main(String[] args) {
        try (FileInputStream in = new FileInputStream("/Users/stepandresvyannikov/Documents/ITP2026/Java/src/Lab11/input.txt")) {
            try (FileOutputStream out = new FileOutputStream("/Users/stepandresvyannikov/Documents/ITP2026/Java/src/Lab11/output.txt")) {
                byte[] buffer = new byte[1024];
                int bytesRead;

                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            } catch (FileNotFoundException | SecurityException ex) {
                System.out.println("Cannot write to output file: " + ex.getMessage());
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Input file does not exist: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("I/O error: " + ex.getMessage());
        }
    }
}