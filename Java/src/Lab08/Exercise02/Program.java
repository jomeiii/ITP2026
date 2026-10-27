package Lab08.Exercise02;

import java.util.EventListenerProxy;

public class Program {
    public static void main(String[] args) {
        Shape[] shapes = new Shape[5];
        shapes[0] = new Circle(16);
        shapes[1] = new Rectangle(14, 1000);
        shapes[2] = new Triangle(4, 3, 5);
        shapes[3] = new Square(1);
        shapes[4] = new Ellipse(526, 475);

        for (Shape shape : shapes) {
            System.out.println("Area of " + shape.getClass().getName() + ": " + shape.getArea());
        }
    }
}
