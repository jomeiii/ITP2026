package Lab11;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;

public class Exercise5 {
    public static void saveImage(String imageUrl) {
        URL url;

        try {
            url = new URL(imageUrl);
        } catch (MalformedURLException e) {
            System.out.println("Invalid URL: " + e.getMessage());
            throw new RuntimeException(e);
        }

        String fileName = url.getFile();
        String destName;

        try {
            destName = "./figures" + fileName.substring(fileName.lastIndexOf("/"));
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Cannot extract filename from URL");
            throw new RuntimeException(e);
        }

        try (InputStream is = url.openStream();
             OutputStream os = new FileOutputStream(destName)) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }

        } catch (FileNotFoundException e) {
            System.out.println("Cannot create output file: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("I/O error while reading or writing image: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}